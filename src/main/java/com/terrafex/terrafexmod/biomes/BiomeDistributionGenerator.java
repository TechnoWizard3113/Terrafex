package com.terrafex.terrafexmod.biomes;

import com.terrafex.terrafexmod.config.WorldConfig;

public final class BiomeDistributionGenerator {

    private static final int REGION_SPACING = 8192;

    private static final double MIN_SITE_OFFSET = 0.2;
    private static final double SITE_OFFSET_RANGE = 0.6;

    private static final long X_POSITION_SALT =
            0x4F1BBCDCBFA54001L;

    private static final long Z_POSITION_SALT =
            0x6A09E667F3BCC909L;

    private static final long FAMILY_SALT =
            0x3C6EF372FE94F82BL;

    private final long seed;

    private final double forestCoverage;
    private final double desertCoverage;
    private final double grasslandCoverage;
    private final double tundraCoverage;

    public BiomeDistributionGenerator(WorldConfig config) {
        if (config == null) {
            throw new IllegalArgumentException(
                    "World configuration cannot be null."
            );
        }

        this.seed = config.seed();

        this.forestCoverage = config.forestCoverage();
        this.desertCoverage = config.desertCoverage();
        this.grasslandCoverage = config.grasslandCoverage();
        this.tundraCoverage = config.tundraCoverage();
    }

    public BiomeFamily familyAt(int blockX, int blockZ) {
        int baseCellX = Math.floorDiv(
                blockX,
                REGION_SPACING
        );

        int baseCellZ = Math.floorDiv(
                blockZ,
                REGION_SPACING
        );

        double nearestDistanceSquared =
                Double.POSITIVE_INFINITY;

        BiomeFamily nearestFamily = null;

        for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {

                int cellX = baseCellX + offsetX;
                int cellZ = baseCellZ + offsetZ;

                double siteX = siteCoordinate(
                        cellX,
                        cellZ,
                        X_POSITION_SALT,
                        true
                );

                double siteZ = siteCoordinate(
                        cellX,
                        cellZ,
                        Z_POSITION_SALT,
                        false
                );

                double dx = blockX - siteX;
                double dz = blockZ - siteZ;

                double distanceSquared =
                        dx * dx + dz * dz;

                if (distanceSquared < nearestDistanceSquared) {
                    nearestDistanceSquared = distanceSquared;

                    nearestFamily = familyForCell(
                            cellX,
                            cellZ
                    );
                }
            }
        }

        return nearestFamily;
    }

    private double siteCoordinate(
            int cellX,
            int cellZ,
            long salt,
            boolean xAxis
    ) {
        double randomOffset = randomUnit(
                hash(seed, cellX, cellZ, salt)
        );

        double normalizedOffset =
                MIN_SITE_OFFSET
                        + randomOffset * SITE_OFFSET_RANGE;

        int cellCoordinate = xAxis ? cellX : cellZ;

        return (
                cellCoordinate + normalizedOffset
        ) * REGION_SPACING;
    }

    private BiomeFamily familyForCell(
            int cellX,
            int cellZ
    ) {
        double selection = randomUnit(
                hash(seed, cellX, cellZ, FAMILY_SALT)
        ) * 100.0;

        if (selection < forestCoverage) {
            return BiomeFamily.FOREST;
        }

        selection -= forestCoverage;

        if (selection < desertCoverage) {
            return BiomeFamily.DESERT;
        }

        selection -= desertCoverage;

        if (selection < grasslandCoverage) {
            return BiomeFamily.GRASSLAND;
        }

        return BiomeFamily.TUNDRA;
    }

    private static long hash(
            long seed,
            long x,
            long z,
            long salt
    ) {
        long value = seed ^ salt;

        value ^= x * 0x9E3779B97F4A7C15L;
        value = mix64(value);

        value ^= z * 0xC2B2AE3D27D4EB4FL;

        return mix64(value);
    }

    private static long mix64(long value) {
        value = (value ^ (value >>> 30))
                * 0xBF58476D1CE4E5B9L;

        value = (value ^ (value >>> 27))
                * 0x94D049BB133111EBL;

        return value ^ (value >>> 31);
    }

    private static double randomUnit(long value) {
        return (value >>> 11) * 0x1.0p-53;
    }
}
