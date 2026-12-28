package com.zayedsarker.x1.settings;

import java.util.Locale;

public enum ProcessingMode {
    LIGHT("light", "Fast basic commands; lowest resource use."),
    MID("mid", "Balanced local processing; recommended."),
    FULL("full", "Use optional processing on demand; may be slower and heavier.");

    private final String preferenceValue;
    private final String description;

    ProcessingMode(String preferenceValue, String description) {
        this.preferenceValue = preferenceValue;
        this.description = description;
    }

    public String getPreferenceValue() {
        return preferenceValue;
    }

    public String getDisplayName() {
        return preferenceValue.substring(0, 1).toUpperCase(Locale.ROOT)
                + preferenceValue.substring(1);
    }

    public String getDescription() {
        return description;
    }

    public static ProcessingMode fromPreference(String value) {
        for (ProcessingMode mode : values()) {
            if (mode.preferenceValue.equalsIgnoreCase(value)
                    || mode.name().equalsIgnoreCase(value)) {
                return mode;
            }
        }
        return MID;
    }
}
