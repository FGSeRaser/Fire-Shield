// Fire Shield – von FGSeRaser (https://github.com/FGSeRaser)
package de.fgseraser.fireshield;

/** Vorlagen: Amazon-Pakete, denen Fire Shield das Internet sperrt. */
public final class Presets {
    private Presets() { }

    /** Werbung und Tracking – Sperrbildschirm-Werbung, Spotlight, Angebote, Metriken. */
    public static final String[] ADS_TRACKING = {
            "com.amazon.kindle.kso",
            "com.amazon.firespotlight",
            "com.amazon.device.sale.service",
            "com.amazon.hybridadidservice",
            "com.amazon.advertisingidsettings",
            "com.amazon.readynowcore",
            "com.amazon.kor.demo",
            "com.amazon.device.metrics",
            "com.amazon.client.metrics",
            "com.amazon.client.metrics.api",
            "com.amazon.dp.logger",
            "com.amazon.wirelessmetrics.service",
            "com.amazon.minerva.client.api",
            "com.fireos.usagestats.proxy",
            "com.fireos.arcus.proxy",
            "com.amazon.nimh",
            "com.amazon.platform",
            "com.amazon.connectivitydiag",
            "com.android.protips"
    };

    /** Fire-OS-Updates (so blockt auch die Fire Toolbox Updates). */
    public static final String[] UPDATES = {
            "com.amazon.device.software.ota",
            "com.amazon.device.software.ota.override",
            "com.amazon.kindle.otter.oobe.forced.ota"
    };

    /** Alexa und Alexa-Kommunikation. */
    public static final String[] ALEXA = {
            "com.amazon.dee.app",
            "com.amazon.dee.alexaonandroidos",
            "com.amazon.tablet.voiceassistant",
            "amazon.speech.sim",
            "com.amazon.afe.app",
            "com.amazon.alexa.multimodal.gemini",
            "com.amazon.alexa.youtube.app",
            "com.amazon.cardinal",
            "com.amazon.smartgenie",
            "com.amazon.comms.kids",
            "amazon.jackson19"
    };

    public static String[] byName(String name) {
        if (name == null) return new String[0];
        switch (name.toLowerCase()) {
            case "ads":
            case "werbung":
                return ADS_TRACKING;
            case "updates":
            case "ota":
                return UPDATES;
            case "alexa":
                return ALEXA;
            default:
                return new String[0];
        }
    }
}
