// Fire Shield – von FGSeRaser (https://github.com/FGSeRaser)
package de.fgseraser.fireshield;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.net.VpnService;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Oberfläche: Schutz an/aus, Vorlagen, App-Liste zum Sperren. Ohne AndroidX – klein und schnell. */
public class MainActivity extends Activity {

    private static final int REQ_VPN = 1;
    private static final String GITHUB = "https://github.com/FGSeRaser";

    static final int BG = Color.rgb(22, 23, 28);
    static final int CARD = Color.rgb(40, 43, 52);
    static final int FG = Color.rgb(234, 236, 242);
    static final int MUTED = Color.rgb(152, 158, 175);
    static final int ACCENT = Color.rgb(255, 140, 26);
    static final int GOOD = Color.rgb(80, 205, 125);

    private final Handler ui = new Handler(Looper.getMainLooper());
    private final List<AppRow> allApps = new ArrayList<>();
    private final List<AppRow> shown = new ArrayList<>();
    private Set<String> blocked = new HashSet<>();

    private TextView status;
    private Button toggle;
    private EditText search;
    private CheckBox showSystem;
    private AppAdapter adapter;
    private TextView listInfo;

    static final class AppRow {
        String label;
        String pkg;
        boolean system;
    }

    // ── Aufbau ──────────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BG);
        blocked = Prefs.blocked(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(16), dp(16), dp(16), dp(8));

        TextView title = text("FIRE SHIELD", 24, ACCENT, true);
        root.addView(title);
        TextView by = text("von FGSeRaser – github.com/FGSeRaser", 13, MUTED, false);
        by.setOnClickListener(v -> openUrl(GITHUB));
        root.addView(by);

        LinearLayout card = card();
        status = text("", 16, FG, true);
        card.addView(status);
        TextView expl = text("Gesperrte Apps bekommen kein Internet mehr – keine Werbung, kein Tracking, keine Updates. Alle anderen Apps laufen ganz normal.", 13, MUTED, false);
        card.addView(expl);
        toggle = button("", true);
        toggle.setOnClickListener(v -> onToggle());
        card.addView(toggle, lp(-1, -2, 0, dp(10), 0, 0));
        root.addView(card, lp(-1, -2, 0, dp(12), 0, 0));

        LinearLayout presets = new LinearLayout(this);
        presets.setOrientation(LinearLayout.HORIZONTAL);
        presets.addView(presetButton("+ Werbung & Tracking", Presets.ADS_TRACKING), weight());
        presets.addView(presetButton("+ Updates", Presets.UPDATES), weight());
        presets.addView(presetButton("+ Alexa", Presets.ALEXA), weight());
        root.addView(presets, lp(-1, -2, 0, dp(12), 0, 0));

        LinearLayout filterRow = new LinearLayout(this);
        filterRow.setOrientation(LinearLayout.HORIZONTAL);
        filterRow.setGravity(Gravity.CENTER_VERTICAL);
        search = new EditText(this);
        search.setHint("App suchen …");
        search.setHintTextColor(MUTED);
        search.setTextColor(FG);
        search.setSingleLine(true);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { applyFilter(); }
        });
        filterRow.addView(search, new LinearLayout.LayoutParams(0, -2, 1f));
        showSystem = new CheckBox(this);
        showSystem.setText("System-Apps");
        showSystem.setTextColor(FG);
        showSystem.setChecked(true);
        showSystem.setOnCheckedChangeListener((b, c) -> applyFilter());
        filterRow.addView(showSystem);
        root.addView(filterRow, lp(-1, -2, 0, dp(8), 0, 0));

        listInfo = text("Lade Apps …", 12, MUTED, false);
        root.addView(listInfo);

        ListView list = new ListView(this);
        list.setDivider(null);
        list.setBackgroundColor(BG);
        adapter = new AppAdapter();
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> toggleApp(shown.get(position)));
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1f));

        setContentView(root);

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 2);
        }
        loadApps();
        refreshStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        ui.post(statusTicker);
    }

    @Override
    protected void onPause() {
        super.onPause();
        ui.removeCallbacks(statusTicker);
    }

    private final Runnable statusTicker = new Runnable() {
        @Override
        public void run() {
            refreshStatus();
            ui.postDelayed(this, 2000);
        }
    };

    // ── Logik ───────────────────────────────────────────────────────────────

    private void loadApps() {
        new Thread(() -> {
            PackageManager pm = getPackageManager();
            List<AppRow> rows = new ArrayList<>();
            for (ApplicationInfo ai : pm.getInstalledApplications(0)) {
                if (ai.packageName.equals(getPackageName())) continue;
                AppRow r = new AppRow();
                r.pkg = ai.packageName;
                CharSequence l = ai.loadLabel(pm);
                r.label = l != null ? l.toString() : ai.packageName;
                r.system = (ai.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
                rows.add(r);
            }
            Collections.sort(rows, (a, b) -> a.label.compareToIgnoreCase(b.label));
            ui.post(() -> {
                allApps.clear();
                allApps.addAll(rows);
                applyFilter();
            });
        }, "FireShield-AppLoader").start();
    }

    private void applyFilter() {
        String q = search.getText().toString().trim().toLowerCase(Locale.ROOT);
        shown.clear();
        // Gesperrte Apps zuerst
        for (int pass = 0; pass < 2; pass++) {
            for (AppRow r : allApps) {
                boolean isBlocked = blocked.contains(r.pkg);
                if ((pass == 0) != isBlocked) continue;
                if (!showSystem.isChecked() && r.system && !isBlocked) continue;
                if (!q.isEmpty() && !r.label.toLowerCase(Locale.ROOT).contains(q) && !r.pkg.toLowerCase(Locale.ROOT).contains(q)) continue;
                shown.add(r);
            }
        }
        adapter.notifyDataSetChanged();
        listInfo.setText(allApps.isEmpty() ? "Lade Apps …" : blocked.size() + " gesperrt · " + shown.size() + " angezeigt · tippen zum Sperren/Freigeben");
    }

    private void toggleApp(AppRow r) {
        if (blocked.contains(r.pkg)) blocked.remove(r.pkg);
        else blocked.add(r.pkg);
        saveAndReload();
        applyFilter();
    }

    private void addPreset(String[] pkgs) {
        Set<String> installed = new HashSet<>();
        for (AppRow r : allApps) installed.add(r.pkg);
        int n = 0;
        for (String p : pkgs) {
            if (installed.contains(p) && blocked.add(p)) n++;
        }
        saveAndReload();
        applyFilter();
        Toast.makeText(this, n + " Apps hinzugefügt", Toast.LENGTH_SHORT).show();
    }

    private void saveAndReload() {
        Prefs.setBlocked(this, blocked);
        if (ShieldVpnService.running) {
            if (blocked.isEmpty()) ShieldVpnService.stop(this);
            else ShieldVpnService.reload(this);
        }
    }

    private void onToggle() {
        if (ShieldVpnService.running) {
            ShieldVpnService.stop(this);
            ui.postDelayed(this::refreshStatus, 400);
            return;
        }
        if (blocked.isEmpty()) {
            Toast.makeText(this, "Erst Apps auswählen, die kein Internet bekommen sollen.", Toast.LENGTH_LONG).show();
            return;
        }
        Intent prep = VpnService.prepare(this);
        if (prep != null) {
            startActivityForResult(prep, REQ_VPN);
        } else {
            onActivityResult(REQ_VPN, RESULT_OK, null);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_VPN) return;
        if (resultCode == RESULT_OK) {
            ShieldVpnService.start(this);
            ui.postDelayed(this::refreshStatus, 600);
        } else {
            Toast.makeText(this, "Ohne VPN-Erlaubnis kann Fire Shield nichts sperren.", Toast.LENGTH_LONG).show();
        }
    }

    private void refreshStatus() {
        if (ShieldVpnService.running) {
            status.setText("● Schutz aktiv – " + ShieldVpnService.blockedApps + " Apps ohne Internet\n"
                    + ShieldVpnService.droppedPackets + " Verbindungsversuche abgefangen");
            status.setTextColor(GOOD);
            toggle.setText("Schutz ausschalten");
            styleButton(toggle, false);
        } else {
            String p = ShieldVpnService.lastProblem;
            status.setText("○ Schutz aus" + (p.isEmpty() ? "" : "\n" + p));
            status.setTextColor(p.isEmpty() ? FG : ACCENT);
            toggle.setText("Schutz einschalten");
            styleButton(toggle, true);
        }
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(this, url, Toast.LENGTH_LONG).show();
        }
    }

    // ── Liste ───────────────────────────────────────────────────────────────

    private final class AppAdapter extends BaseAdapter {
        @Override public int getCount() { return shown.size(); }
        @Override public Object getItem(int position) { return shown.get(position); }
        @Override public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            LinearLayout row;
            if (convertView instanceof LinearLayout) {
                row = (LinearLayout) convertView;
            } else {
                row = new LinearLayout(MainActivity.this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(8), dp(8), dp(8), dp(8));
                CheckBox cb = new CheckBox(MainActivity.this);
                cb.setClickable(false);
                cb.setFocusable(false);
                row.addView(cb);
                LinearLayout texts = new LinearLayout(MainActivity.this);
                texts.setOrientation(LinearLayout.VERTICAL);
                texts.addView(text("", 15, FG, false));
                texts.addView(text("", 11, MUTED, false));
                row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
            }
            AppRow r = shown.get(position);
            boolean isBlocked = blocked.contains(r.pkg);
            CheckBox cb = (CheckBox) row.getChildAt(0);
            cb.setChecked(isBlocked);
            LinearLayout texts = (LinearLayout) row.getChildAt(1);
            TextView l1 = (TextView) texts.getChildAt(0);
            TextView l2 = (TextView) texts.getChildAt(1);
            l1.setText(r.label);
            l1.setTextColor(isBlocked ? ACCENT : FG);
            l2.setText(r.pkg + (isBlocked ? "  ·  kein Internet" : ""));
            return row;
        }
    }

    // ── kleine UI-Helfer ────────────────────────────────────────────────────

    private int dp(int v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }

    private TextView text(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, dp(2), 0, dp(2));
        return t;
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(16), dp(14), dp(16), dp(16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(CARD);
        bg.setCornerRadius(dp(12));
        c.setBackground(bg);
        return c;
    }

    private Button button(String s, boolean primary) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        styleButton(b, primary);
        return b;
    }

    private void styleButton(Button b, boolean primary) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(primary ? ACCENT : Color.rgb(52, 56, 67));
        bg.setCornerRadius(dp(10));
        b.setBackground(bg);
        b.setTextColor(primary ? Color.rgb(25, 20, 10) : FG);
        b.setTypeface(Typeface.DEFAULT_BOLD);
    }

    private Button presetButton(String label, String[] pkgs) {
        Button b = button(label, false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        b.setOnClickListener(v -> addPreset(pkgs));
        return b;
    }

    private LinearLayout.LayoutParams weight() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1f);
        p.setMargins(dp(3), 0, dp(3), 0);
        return p;
    }

    private static LinearLayout.LayoutParams lp(int w, int h, int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(l, t, r, b);
        return p;
    }
}
