package com.terrafex.terrafexmod.mountains;

import com.terrafex.terrafexmod.geography.GeographicRegion;

public final class MountainTerrainGenerator {

    private static final long RIDGE_WARP_SALT =
            0x9E3779B97F4A7C15L;

    private static final long RIDGE_SHAPE_SALT =
            0xC2B2AE3D27D4EB4FL;

    private static final long REGIONAL_SALT =
            0x165667B19E3779F9L;

    private static final long DETAIL_SALT =
            0xD6E8FEB86659FD93L;

    private static final double RIDGE_BAND_WIDTH = 0.17;

    private static final double FOOTHILL_STRENGTH = 0.12;

    private static final double RIDGE_STRENGTH = 0.88;

    private static final double[] RIDGE_OFFSETS = {
            -0.58,
            0.0,
            0.58
    };

    public double elevationStrengthAt(
            GeographicRegion range,
            double x,
            double z,
            long worldSeed
    ) {
        if (range == null) {
            throw new IllegalArgumentException(
                    "Mountain range cannot be null."
            );
        }

        if (!Double.isFinite(x) || !Double.isFinite(z)) {
            throw new IllegalArgumentException(
                    "Coordinates must be finite."
            );
        }

        if (
                range.type()
                        != GeographicRegion.RegionType.MOUNTAIN_RANGE
        ) {
            return 0.0;
        }

        double dx = x - range.centerX();
        double dz = z - range.centerZ();

        double cos = Math.cos(range.rotation());
        double sin = Math.sin(range.rotation());

        double localX = dx * cos + dz * sin;
        double localZ = -dx * sin + dz * cos;

        double normalizedX = localX / range.radiusX();
        double normalizedZ = localZ / range.radiusZ();

        if (
                Math.abs(normalizedX) >= 1.0
                        || Math.abs(normalizedZ) >= 1.0
        ) {
            return 0.0;
        }

        long rangeSeed = worldSeed
                ^ ((long) range.id() * RIDGE_WARP_SALT);

        double longitudinalEnvelope = smoothStep(
                clamp(1.0 - Math.abs(normalizedX), 0.0, 1.0)
        );

        double transverseEnvelope = smoothStep(
                clamp(1.0 - Math.abs(normalizedZ), 0.0, 1.0)
        );

        double rangeEnvelope =
                longitudinalEnvelope * transverseEnvelope;

        if (rangeEnvelope <= 0.0) {
            return 0.0;
        }

        double broadWarp = valueNoise(
                localX / 1800.0,
                localZ / 900.0,
                rangeSeed ^ RIDGE_WARP_SALT
        );

        double fineWarp = valueNoise(
                localX / 650.0,
                localZ / 450.0,
                rangeSeed ^ DETAIL_SALT
        );

        double ridgeWarp =
                broadWarp * 0.12
                        + fineWarp * 0.045;

        double broadRegionalVariation = valueNoise(
                localX / 1500.0,
                localZ / 650.0,
                rangeSeed ^ REGIONAL_SALT
        );

        double mediumVariation = valueNoise(
                localX / 550.0,
                localZ / 260.0,
                rangeSeed ^ RIDGE_SHAPE_SALT
        );

        double fineVariation = valueNoise(
                localX / 180.0,
                localZ / 100.0,
                rangeSeed ^ DETAIL_SALT
        );

        double peakVariation =
                0.62
                        + (broadRegionalVariation + 1.0) * 0.14
                        + (mediumVariation + 1.0) * 0.07;

        peakVariation = clamp(
                peakVariation,
                0.35,
                1.0
        );

        double mainRidgeStrength = 0.0;

        for (int i = 0; i < RIDGE_OFFSETS.length; i++) {

            double ridgeOffset = RIDGE_OFFSETS[i];

            double ridgeCenter =
                    ridgeOffset + ridgeWarp;

            double ridgeDistance = normalizedZ - ridgeCenter;

            double normalizedRidgeDistance =
                    ridgeDistance / RIDGE_BAND_WIDTH;

            double ridgeBand = Math.exp(
                    -normalizedRidgeDistance
                            * normalizedRidgeDistance
            );

            long ridgeSeed = rangeSeed
                    ^ ((long) i * RIDGE_SHAPE_SALT);

            double longitudinalRidge = ridgeNoise(
                    localX / 420.0,
                    localX / 1050.0,
                    ridgeSeed
            );

            double secondaryRidge = ridgeNoise(
                    localX / 190.0,
                    localX / 520.0,
                    ridgeSeed ^ DETAIL_SALT
            );

            double ridgeTexture =
                    longitudinalRidge * 0.72
                            + secondaryRidge * 0.28;

            double ridgeHeight =
                    0.48 + ridgeTexture * 0.52;

            double candidateStrength =
                    ridgeBand
                            * ridgeHeight
                            * peakVariation;

            mainRidgeStrength = Math.max(
                    mainRidgeStrength,
                    candidateStrength
            );
        }

        /*
         * Add smaller geological variation across the mountain
         * system without turning the entire range into solid peaks.
         */
        double geologicalVariation =
                0.5
                        + 0.25 * broadRegionalVariation
                        + 0.17 * mediumVariation
                        + 0.08 * fineVariation;

        geologicalVariation = clamp(
                geologicalVariation,
                0.15,
                1.0
        );

        /*
         * The foothill layer remains present between ridges,
         * while the ridge layer creates the major elevation changes.
         */
        double foothills =
                FOOTHILL_STRENGTH
                        * transverseEnvelope;

        double ridges =
                RIDGE_STRENGTH
                        * mainRidgeStrength;

        double mountainProfile =
                foothills + ridges;

        double strength =
                rangeEnvelope
                        * mountainProfile
                        * geologicalVariation;

        return clamp(strength, 0.0, 1.0);
    }

    private static double ridgeNoise(
            double x,
            double secondaryX,
            long seed
    ) {
        double first = valueNoise(
                x,
                secondaryX,
                seed
        );

        double second = valueNoise(
                x * 1.8,
                secondaryX * 1.6,
                seed ^ REGIONAL_SALT
        );

        double combined =
                first * 0.7 + second * 0.3;

        return 1.0 - Math.abs(combined);
    }

    private static double valueNoise(
            double x,
            double z,
            long seed
    ) {
        long x0 = (long) Math.floor(x);
        long z0 = (long) Math.floor(z);

        long x1 = x0 + 1;
        long z1 = z0 + 1;

        double tx = smooth(x - x0);
        double tz = smooth(z - z0);

        double a = latticeNoise(x0, z0, seed);
        double b = latticeNoise(x1, z0, seed);
        double c = latticeNoise(x0, z1, seed);
        double d = latticeNoise(x1, z1, seed);

        double top = interpolate(a, b, tx);
        double bottom = interpolate(c, d, tx);

        return interpolate(top, bottom, tz);
    }

    private static double latticeNoise(
            long x,
            long z,
            long seed
    ) {
        long value = seed;

        value ^= x * 0x9E3779B97F4A7C15L;
        value = Long.rotateLeft(value, 27);

        value ^= z * 0xC2B2AE3D27D4EB4FL;

        value ^= value >>> 30;
        value *= 0xBF58476D1CE4E5B9L;

        value ^= value >>> 27;
        value *= 0x94D049BB133111EBL;

        value ^= value >>> 31;

        return ((value >>> 11) * 0x1.0p-53) * 2.0 - 1.0;
    }

    private static double smooth(double value) {
        return value * value * (3.0 - 2.0 * value);
    }

    private static double smoothStep(double value) {
        double t = clamp(value, 0.0, 1.0);

        return t * t * (3.0 - 2.0 * t);
    }

    private static double interpolate(
            double a,
            double b,
            double amount
    ) {
        return a + (b - a) * amount;
    }

    private static double clamp(
            double value,
            double minimum,
            double maximum
    ) {
        return Math.max(
                minimum,
                Math.min(maximum, value)
        );
    }
}
