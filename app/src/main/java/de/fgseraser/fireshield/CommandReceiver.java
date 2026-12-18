// Fire Shield – von FGSeRaser (https://github.com/FGSeRaser)
package de.fgseraser.fireshield;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.VpnService;

import java.util.Arrays;
import java.util.Set;

/**
 * Steuerung per ADB, z. B. durch Fire Booster:
 *   am broadcast -n de.fgseraser.fireshield/.CommandReceiver -a de.fgseraser.fireshield.COMMAND
 *       --es block com.a,com.b   (Liste ersetzen)
 *       --es add com.c           (hinzufügen)      --es remove com.d (entfernen)
 *       --es preset ads|updates|alexa              (Vorlage hinzufügen)
 *       --ez enable true|false                     (Schutz an/aus)
 * Ohne Parameter wird nur der Status zurückgegeben.
 * Geschützt durch android.permission.DUMP (nur ADB-Shell/System).
 */
public class CommandReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Set<String> set = Prefs.blocked(context);
        boolean changed = false;

        String block = intent.getStringExtra("block");
        if (block != null) {
            set.clear();
            set.addAll(split(block));
            changed = true;
        }
        String add = intent.getStringExtra("add");
        if (add != null) changed |= set.addAll(split(add));
        String remove = intent.getStringExtra("remove");
        if (remove != null) changed |= set.removeAll(split(remove));
        String preset = intent.getStringExtra("preset");
        if (preset != null) changed |= set.addAll(Arrays.asList(Presets.byName(preset)));

        if (changed) Prefs.setBlocked(context, set);

        String problem = "";
        if (intent.hasExtra("enable")) {
            boolean on = intent.getBooleanExtra("enable", false);
            if (on) {
                if (VpnService.prepare(context) != null) {
                    problem = "VPN-Erlaubnis fehlt (appops ACTIVATE_VPN allow)";
                } else {
                    ShieldVpnService.start(context);
                }
            } else {
                Prefs.setEnabled(context, false);
                ShieldVpnService.stop(context);
            }
        } else if (changed) {
            ShieldVpnService.reload(context);
        }

        String status = "running=" + ShieldVpnService.running
                + " enabled=" + Prefs.enabled(context)
                + " apps=" + Prefs.blocked(context).size()
                + " active=" + ShieldVpnService.blockedApps
                + " dropped=" + ShieldVpnService.droppedPackets
                + (problem.isEmpty() ? "" : " problem=" + problem.replace(' ', '_'))
                + (ShieldVpnService.lastProblem.isEmpty() ? "" : " last=" + ShieldVpnService.lastProblem.replace(' ', '_'));
        setResultCode(1);
        setResultData(status);
    }

    private static java.util.List<String> split(String s) {
        java.util.List<String> out = new java.util.ArrayList<>();
        for (String p : s.split("[,;\\s]+")) {
            if (!p.trim().isEmpty()) out.add(p.trim());
        }
        return out;
    }
}
