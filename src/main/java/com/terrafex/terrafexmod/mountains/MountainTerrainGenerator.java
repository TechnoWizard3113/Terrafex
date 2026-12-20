
package com.terrafex.terrafexmod.mountains;

import com.terrafex.terrafexmod.geography.GeographicRegion;

public final class MountainTerrainGenerator {

    private static final long COARSE_SALT =
            0x9E3779B97F4A7C15L;

    private static final long MEDIUM_SALT =
            0xC2B2AE3D27D4EB4FL;

    private static final long FINE_SALT =
            0x165667B19E3779F9L;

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

        if (range.type()
                != GeographicRegion.RegionType.MOUNTAIN_RANGE) {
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

        double distance = Math.sqrt(
                normalizedX * normalizedX
                        + normalizedZ * normalizedZ
        );

        if (distance >= 1.0) {
            return 0.0;
        }

        long rangeSeed = worldSeed
                ^ ((long) range.id() * COARSE_SALT);

        // Broad ridges with long, continuous shapes.
        double coarseRidges = ridgeNoise(
                localX / 850.0,
                localZ / 230.0,
                rangeSeed ^ COARSE_SALT
        );

        // Medium ridges create secondary peaks and valleys.
        double mediumRidges = ridgeNoise(
                localX / 400.0,
                localZ / 110.0,
                rangeSeed ^ MEDIUM_SALT
        );

        // Fine ridges add smaller-scale geological variation.
        double fineRidges = ridgeNoise(
                localX / 160.0,
                localZ / 55.0,
                rangeSeed ^ FINE_SALT
        );

        double ridgeStructure =
                coarseRidges * 0.50
                        + mediumRidges * 0.30
                        + fineRidges * 0.20;

        // Make the range gradually disappear at its edges.
        double rangeEnvelope = 1.0 - smooth(distance);

        // Keep valleys lower than the ridges.
        double valleyAndRidgeProfile =
                0.12 + ridgeStructure * 0.88;

        // Large-scale variation changes the relative height
        // of different sections of the mountain range.
        double regionalVariation = valueNoise(
                localX / 1200.0,
                localZ / 600.0,
                rangeSeed ^ 0xD6E8FEB86659FD93L
        );

        double regionalMultiplier =
                0.80 + (regionalVariation + 1.0) * 0.10;

        double strength =
                rangeEnvelope
                        * valleyAndRidgeProfile
                        * regionalMultiplier;

        return clamp(strength, 0.0, 1.0);
    }

    private static double ridgeNoise(
            double x,
            double z,
            long seed
    ) {
        double noise = valueNoise(x, z, seed);

        return 1.0 - Math.abs(noise);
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
        return Math.max(minimum, Math.min(maximum, value));
    }
}
