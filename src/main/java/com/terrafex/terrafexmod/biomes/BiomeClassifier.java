package com.terrafex.terrafexmod.biomes;

import com.terrafex.terrafexmod.climate.ClimateData;

public final class BiomeClassifier {

    private static final int SEA_LEVEL = 63;

    private static final int MOUNTAIN_HEIGHT_THRESHOLD = 160;

    private static final int DEFAULT_SNOW_LINE = 190;

    public BiomeType classify(
            ClimateData climate,
            int surfaceHeight
    ) {
        validateClimate(climate);

        if (surfaceHeight <= SEA_LEVEL) {
            return BiomeType.OCEAN;
        }

        double temperature =
                climate.meanAnnualTemperatureCelsius();

        double precipitation =
                climate.annualPrecipitationMm();

        if (isMountainous(surfaceHeight)) {
            return classifyMountain(
                    temperature,
                    surfaceHeight
            );
        }

        if (temperature <= 0.0) {
            return BiomeType.TUNDRA;
        }

        if (temperature < 8.0) {
            if (precipitation >= 600.0) {
                return BiomeType.TAIGA;
            }

            return BiomeType.GRASSLAND;
        }

        if (temperature >= 24.0) {
            if (precipitation >= 1100.0) {
                return BiomeType.TROPICAL_RAINFOREST;
            }

            if (precipitation >= 500.0) {
                return BiomeType.SAVANNA;
            }

            return BiomeType.DESERT;
        }

        if (temperature >= 12.0) {
            if (precipitation >= 650.0) {
                return BiomeType.TEMPERATE_FOREST;
            }

            if (precipitation >= 300.0) {
                return BiomeType.GRASSLAND;
            }

            return BiomeType.DESERT;
        }

        if (precipitation >= 600.0) {
            return BiomeType.TEMPERATE_FOREST;
        }

        if (precipitation >= 300.0) {
            return BiomeType.GRASSLAND;
        }

        return BiomeType.DESERT;
    }

    public BiomeType classify(
            ClimateData climate,
            int surfaceHeight,
            BiomeFamily family
    ) {
        validateClimate(climate);

        if (family == null) {
            throw new IllegalArgumentException(
                    "Biome family cannot be null."
            );
        }

        if (surfaceHeight <= SEA_LEVEL) {
            return BiomeType.OCEAN;
        }

        double temperature =
                climate.meanAnnualTemperatureCelsius();

        if (isMountainous(surfaceHeight)) {
            return classifyMountain(
                    temperature,
                    surfaceHeight
            );
        }

        return switch (family) {
            case FOREST -> classifyForest(
                    temperature,
                    climate
            );

            case DESERT -> BiomeType.DESERT;

            case GRASSLAND -> classifyGrassland(
                    temperature
            );

            case TUNDRA -> BiomeType.TUNDRA;
        };
    }

    private BiomeType classifyMountain(
            double temperature,
            int surfaceHeight
    ) {
        if (
                surfaceHeight >= DEFAULT_SNOW_LINE
                        || temperature <= 0.0
        ) {
            return BiomeType.SNOWY_MOUNTAINS;
        }

        return BiomeType.MOUNTAINS;
    }

    private boolean isMountainous(int surfaceHeight) {
        return surfaceHeight >= MOUNTAIN_HEIGHT_THRESHOLD;
    }

    private BiomeType classifyForest(
            double temperature,
            ClimateData climate
    ) {
        if (temperature < 8.0) {
            return BiomeType.TAIGA;
        }

        if (
                temperature >= 24.0
                        && climate.annualPrecipitationMm() >= 1100.0
        ) {
            return BiomeType.TROPICAL_RAINFOREST;
        }

        return BiomeType.TEMPERATE_FOREST;
    }

    private BiomeType classifyGrassland(double temperature) {
        if (temperature >= 24.0) {
            return BiomeType.SAVANNA;
        }

        return BiomeType.GRASSLAND;
    }

    private static void validateClimate(ClimateData climate) {
        if (climate == null) {
            throw new IllegalArgumentException(
                    "Climate data cannot be null."
            );
        }
    }
}
