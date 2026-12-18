// Fire Shield – von FGSeRaser (https://github.com/FGSeRaser)
package de.fgseraser.fireshield;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.VpnService;
import android.os.Build;
import android.os.ParcelFileDescriptor;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Set;

/**
 * "Schwarzes Loch"-VPN: Nur die gesperrten Apps werden in das VPN geleitet (addAllowedApplication)
 * und ihre Pakete werden verworfen. Alle anderen Apps laufen ganz normal am VPN vorbei –
 * kein Tempo-Verlust, kein Akku-Fresser, Private DNS bleibt für sie aktiv.
 */
public class ShieldVpnService extends VpnService {

    public static final String ACTION_START = "de.fgseraser.fireshield.START";
    public static final String ACTION_STOP = "de.fgseraser.fireshield.STOP";
    public static final String ACTION_RELOAD = "de.fgseraser.fireshield.RELOAD";

    private static final String CHANNEL = "shield";
    private static final int NOTIF_ID = 66;

    /** Für Anzeige in der App und Status per ADB. */
    public static volatile boolean running = false;
    public static volatile int blockedApps = 0;
    public static volatile long droppedPackets = 0;
    public static volatile String lastProblem = "";

    private ParcelFileDescriptor tun;
    private Drainer drainer;

    // ── Steuerung von außen ─────────────────────────────────────────────────

    public static void start(Context c) {
        send(c, ACTION_START);
    }

    public static void stop(Context c) {
        Prefs.setEnabled(c, false);
        // Läuft der Dienst nicht, gibt es nichts zu stoppen (und Android erlaubt den Start aus dem Hintergrund evtl. nicht)
        if (running) send(c, ACTION_STOP);
    }

    public static void reload(Context c) {
        if (running) send(c, ACTION_RELOAD);
    }

    private static void send(Context c, String action) {
        Intent i = new Intent(c, ShieldVpnService.class).setAction(action);
        if (Build.VERSION.SDK_INT >= 26 && !ACTION_STOP.equals(action)) {
            c.startForegroundService(i);
        } else {
            c.startService(i);
        }
    }

    // ── Lebenszyklus ────────────────────────────────────────────────────────

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent != null ? intent.getAction() : null;
        // Start durch das System (Always-on-VPN / Neustart) kommt ohne eigene Aktion
        if (action == null || VpnService.SERVICE_INTERFACE.equals(action)) action = ACTION_START;

        if (ACTION_STOP.equals(action)) {
            Prefs.setEnabled(this, false);
            shutdown();
            stopForegroundCompat();
            stopSelf();
            return START_NOT_STICKY;
        }

        startForeground(NOTIF_ID, buildNotification("Fire Shield startet …"));
        Prefs.setEnabled(this, true);
        if (!establish()) {
            stopForegroundCompat();
            stopSelf();
            return START_NOT_STICKY;
        }
        return START_STICKY;
    }

    @Override
    public void onRevoke() {
        // Eine andere VPN-App hat übernommen oder der Nutzer hat das VPN beendet
        Prefs.setEnabled(this, false);
        lastProblem = "VPN wurde von Android beendet (andere VPN-App?)";
        shutdown();
        stopForegroundCompat();
        stopSelf();
        super.onRevoke();
    }

    @Override
    public void onDestroy() {
        shutdown();
        super.onDestroy();
    }

    // ── VPN aufbauen ────────────────────────────────────────────────────────

    /** Baut das VPN (neu) auf. Gibt false zurück, wenn nichts zu tun ist oder es nicht geht. */
    private synchronized boolean establish() {
        Set<String> pkgs = Prefs.blocked(this);
        Builder b = new Builder();
        b.setSession("Fire Shield");
        b.setBlocking(true);
        b.setMtu(1500);
        b.addAddress("10.66.66.1", 32);
        b.addRoute("0.0.0.0", 0);
        try {
            b.addAddress("fd00:66:66::1", 128);
            b.addRoute("::", 0);
        } catch (IllegalArgumentException ignored) {
            // Gerät ohne IPv6 im VPN – egal, IPv4 reicht
        }

        int added = 0;
        PackageManager pm = getPackageManager();
        for (String p : pkgs) {
            try {
                pm.getApplicationInfo(p, 0);
                b.addAllowedApplication(p);
                added++;
            } catch (PackageManager.NameNotFoundException ignored) {
                // App nicht (mehr) auf dem Tablet
            }
        }

        // WICHTIG: Ohne erlaubte App würde Android ALLE Apps ins VPN schicken = kein Internet mehr.
        if (added == 0) {
            lastProblem = "Keine gesperrte App auf diesem Tablet gefunden.";
            shutdown();
            return false;
        }

        ParcelFileDescriptor fresh;
        try {
            fresh = b.establish();
        } catch (Exception e) {
            lastProblem = "VPN konnte nicht starten: " + e.getMessage();
            shutdown();
            return false;
        }
        if (fresh == null) {
            lastProblem = "VPN-Erlaubnis fehlt – bitte Fire Shield öffnen und erlauben.";
            shutdown();
            return false;
        }

        // Altes Interface erst schließen, wenn das neue steht (kein Loch beim Neuladen)
        ParcelFileDescriptor old = tun;
        Drainer oldDrainer = drainer;
        tun = fresh;
        drainer = new Drainer(fresh);
        drainer.start();
        if (oldDrainer != null) oldDrainer.interrupt();
        closeQuietly(old);

        blockedApps = added;
        running = true;
        lastProblem = "";
        notifyStatus("Schutz aktiv – " + added + (added == 1 ? " App" : " Apps") + " ohne Internet");
        return true;
    }

    private synchronized void shutdown() {
        running = false;
        if (drainer != null) {
            drainer.interrupt();
            drainer = null;
        }
        closeQuietly(tun);
        tun = null;
    }

    private static void closeQuietly(ParcelFileDescriptor pfd) {
        if (pfd == null) return;
        try {
            pfd.close();
        } catch (IOException ignored) {
        }
    }

    /** Liest alle Pakete der gesperrten Apps und wirft sie weg. */
    private static final class Drainer extends Thread {
        private final ParcelFileDescriptor pfd;

        Drainer(ParcelFileDescriptor pfd) {
            super("FireShield-Drainer");
            this.pfd = pfd;
            setDaemon(true);
        }

        @Override
        public void run() {
            byte[] buf = new byte[32767];
            try (FileInputStream in = new FileInputStream(pfd.getFileDescriptor())) {
                while (!isInterrupted()) {
                    int n = in.read(buf);
                    if (n < 0) break;
                    if (n > 0) droppedPackets++;
                }
            } catch (IOException ignored) {
                // Interface wurde geschlossen – Thread endet
            }
        }
    }

    // ── Benachrichtigung ────────────────────────────────────────────────────

    private void notifyStatus(String text) {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.notify(NOTIF_ID, buildNotification(text));
    }

    @SuppressWarnings("deprecation")
    private Notification buildNotification(String text) {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        Notification.Builder nb;
        if (Build.VERSION.SDK_INT >= 26) {
            if (nm != null && nm.getNotificationChannel(CHANNEL) == null) {
                NotificationChannel ch = new NotificationChannel(CHANNEL, "Fire Shield", NotificationManager.IMPORTANCE_LOW);
                ch.setShowBadge(false);
                nm.createNotificationChannel(ch);
            }
            nb = new Notification.Builder(this, CHANNEL);
        } else {
            nb = new Notification.Builder(this);
        }
        int piFlags = Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0;
        PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), piFlags);
        return nb.setSmallIcon(R.drawable.ic_stat_shield)
                .setContentTitle("Fire Shield")
                .setContentText(text)
                .setContentIntent(open)
                .setOngoing(true)
                .build();
    }

    @SuppressWarnings("deprecation")
    private void stopForegroundCompat() {
        if (Build.VERSION.SDK_INT >= 24) {
            stopForeground(STOP_FOREGROUND_REMOVE);
        } else {
            stopForeground(true);
        }
    }
}
