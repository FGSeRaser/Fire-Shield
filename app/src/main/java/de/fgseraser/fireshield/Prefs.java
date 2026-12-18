// Fire Shield – von FGSeRaser (https://github.com/FGSeRaser)
package de.fgseraser.fireshield;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

/** Gespeicherte Einstellungen: welche Apps kein Internet bekommen und ob der Schutz an ist. */
public final class Prefs {
    private static final String FILE = "fireshield";
    private static final String KEY_BLOCKED = "blocked";
    private static final String KEY_ENABLED = "enabled";

    private Prefs() { }

    private static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static Set<String> blocked(Context c) {
        // Kopie zurückgeben – das Original-Set von SharedPreferences darf nicht verändert werden
        return new HashSet<>(sp(c).getStringSet(KEY_BLOCKED, new HashSet<String>()));
    }

    public static void setBlocked(Context c, Set<String> pkgs) {
        Set<String> clean = new HashSet<>();
        for (String p : pkgs) {
            if (p != null && !p.trim().isEmpty() && !p.trim().equals(c.getPackageName())) clean.add(p.trim());
        }
        sp(c).edit().putStringSet(KEY_BLOCKED, clean).apply();
    }

    public static boolean enabled(Context c) {
        return sp(c).getBoolean(KEY_ENABLED, false);
    }

    public static void setEnabled(Context c, boolean on) {
        sp(c).edit().putBoolean(KEY_ENABLED, on).apply();
    }
}
