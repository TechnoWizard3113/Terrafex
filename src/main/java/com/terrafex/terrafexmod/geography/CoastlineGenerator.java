
package com.terrafex.terrafexmod.geography;

public final class CoastlineGenerator {

    private static final double BROAD_SCALE = 1800.0;
    private static final double MEDIUM_SCALE = 700.0;
    private static final double FINE_SCALE = 250.0;

    private static final double BROAD_STRENGTH = 0.065;
    private static final double MEDIUM_STRENGTH = 0.025;
    private static final double FINE_STRENGTH = 0.010;

    private static final long REGION_SALT =
            0x9E3779B97F4A7C15L;

    public double landStrengthAt(
            GeographicRegion region,
            double x,
            double z,
            long worldSeed
    ) {
        if (region == null) {
            throw new IllegalArgumentException(
                    "Geographic region cannot be null."
            );
        }

        if (!Double.isFinite(x) || !Double.isFinite(z)) {
            throw new IllegalArgumentException(
                    "Coordinates must be finite."
            );
        }

        if (region.type() != GeographicRegion.RegionType.CONTINENT) {
            return 0.0;
        }

        double dx = x - region.centerX();
        double dz = z - region.centerZ();

        double cos = Math.cos(region.rotation());
        double sin = Math.sin(region.rotation());

        double rotatedX = dx * cos + dz * sin;
        double rotatedZ = -dx * sin + dz * cos;

        double normalizedX = rotatedX / region.radiusX();
        double normalizedZ = rotatedZ / region.radiusZ();

        double normalizedDistance = Math.sqrt(
                normalizedX * normalizedX
                        + normalizedZ * normalizedZ
        );

        long regionSeed = worldSeed
                ^ ((long) region.id() * REGION_SALT);

        double broadNoise = valueNoise(
                x / BROAD_SCALE,
                z / BROAD_SCALE,
                regionSeed
        );

        double mediumNoise = valueNoise(
                x / MEDIUM_SCALE,
                z / MEDIUM_SCALE,
                regionSeed + 0xC2B2AE3D27D4EB4FL
        );

        double fineNoise = valueNoise(
                x / FINE_SCALE,
                z / FINE_SCALE,
                regionSeed + 0x165667B19E3779F9L
        );

        double coastlineDistortion =
                broadNoise * BROAD_STRENGTH
                        + mediumNoise * MEDIUM_STRENGTH
                        + fineNoise * FINE_STRENGTH;

        double distortedDistance =
                normalizedDistance + coastlineDistortion;

        return clamp(1.0 - distortedDistance, 0.0, 1.0);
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
