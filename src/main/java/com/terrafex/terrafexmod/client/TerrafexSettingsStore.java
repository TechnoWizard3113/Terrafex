package com.terrafex.terrafexmod.client;

import com.terrafex.terrafexmod.config.TerrafexWorldSettings;

public final class TerrafexSettingsStore {

    private static volatile TerrafexWorldSettings settings =
            TerrafexWorldSettings.defaults();

    private TerrafexSettingsStore() {
    }

    public static TerrafexWorldSettings get() {
        return settings;
    }

    public static void set(TerrafexWorldSettings newSettings) {
        if (newSettings == null) {
            throw new IllegalArgumentException(
                    "Terrafex settings cannot be null."
            );
        }

        settings = newSettings;
    }

    public static void reset() {
        settings = TerrafexWorldSettings.defaults();
    }
}
