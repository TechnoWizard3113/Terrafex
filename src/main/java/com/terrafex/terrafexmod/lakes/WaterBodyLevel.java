package com.terrafex.terrafexmod.lakes;

public record WaterBodyLevel(
        WaterBody waterBody,
        int surfaceHeight
) {

    private static final int SEA_LEVEL = 63;

    public WaterBodyLevel {
        if (waterBody == null) {
            throw new IllegalArgumentException(
                    "Water body cannot be null."
            );
        }

        if (surfaceHeight <= SEA_LEVEL) {
            throw new IllegalArgumentException(
                    "Inland water surface must be above sea level."
            );
        }
    }
}
