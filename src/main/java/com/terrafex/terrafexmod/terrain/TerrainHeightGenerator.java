
package com.terrafex.terrafexmod.terrain;

import com.terrafex.terrafexmod.boundary.WorldBoundaryCalculator;
import com.terrafex.terrafexmod.boundary.WorldBoundaryZone;
import com.terrafex.terrafexmod.config.WorldConfig;
import com.terrafex.terrafexmod.geography.GeographicRegion;

import java.util.List;
import java.util.OptionalInt;

public final class TerrainHeightGenerator {

    public static final int SEA_LEVEL = 63;

    private static final double MAX_LAND_ELEVATION = 210.0;

    private static final long COAST_NOISE_SALT =
            0x9E3779B97F4A7C15L;

    private static final long TERRAIN_NOISE_SALT =
            0xC2B2AE3D27D4EB4FL;

    private final long seed;

    private final List<GeographicRegion> continents;

    private final WorldBoundaryCalculator boundaryCalculator;

    private final int spawnX;
    private final int spawnZ;

    public TerrainHeightGenerator(
            WorldConfig config,
            List<GeographicRegion> continents,
            int spawnX,
            int spawnZ
    ) {
        if (config == null) {
            throw new IllegalArgumentException(
                    "World configuration cannot be null."
            );
        }

        if (continents == null) {
            throw new IllegalArgumentException(
                    "Continents cannot be null."
            );
        }

        this.seed = config.seed();
        this.continents = List.copyOf(continents);

        this.spawnX = spawnX;
        this.spawnZ = spawnZ;

        this.boundaryCalculator = new WorldBoundaryCalculator(
                config.boundaryConfig(),
                spawnX,
                spawnZ
        );
    }

    public OptionalInt surfaceHeightAt(
            int blockX,
            int blockZ
    ) {
        WorldBoundaryZone zone =
                boundaryCalculator.classify(blockX, blockZ);

        if (zone == WorldBoundaryZone.VANILLA
                || zone == WorldBoundaryZone.OUTSIDE_WORLD) {
            return OptionalInt.empty();
        }

        if (zone == WorldBoundaryZone.BOUNDARY_OCEAN) {
            return OptionalInt.of(SEA_LEVEL);
        }

        double localX = (double) blockX - spawnX;
        double localZ = (double) blockZ - spawnZ;

        double maximumLandStrength = 0.0;

        double coastNoise = fractalNoise(
                localX / 2800.0,
                localZ / 2800.0,
                seed ^ COAST_NOISE_SALT
        );

        for (GeographicRegion continent : continents) {

            if (continent.type()
                    != GeographicRegion.RegionType.CONTINENT) {
                continue;
            }

            double distance = normalizedDistance(
                    continent,
                    localX,
                    localZ
            );

            double distortedDistance =
                    distance + coastNoise * 0.045;

            double landStrength = 1.0 - distortedDistance;

            maximumLandStrength = Math.max(
                    maximumLandStrength,
                    landStrength
            );
        }

        if (maximumLandStrength <= 0.0) {
            return OptionalInt.of(SEA_LEVEL);
        }

        double strength = Math.min(1.0, maximumLandStrength);

        double smoothedStrength =
                strength * strength * (3.0 - 2.0 * strength);

        double baseElevation = MAX_LAND_ELEVATION
                * Math.pow(smoothedStrength, 0.72);

        double terrainNoise = fractalNoise(
                localX / 400.0,
                localZ / 400.0,
                seed ^ TERRAIN_NOISE_SALT
        );

        double relief = terrainNoise
                * (3.0 + 24.0 * smoothedStrength);

        double elevation = Math.max(
                0.0,
                baseElevation + relief
        );

        return OptionalInt.of(
                SEA_LEVEL + (int) Math.round(elevation)
        );
    }

    private static double normalizedDistance(
            GeographicRegion region,
            double x,
            double z
    ) {
        double dx = x - region.centerX();
        double dz = z - region.centerZ();

        double cos = Math.cos(region.rotation());
        double sin = Math.sin(region.rotation());

        double rotatedX = dx * cos + dz * sin;
        double rotatedZ = -dx * sin + dz * cos;

        double normalizedX = rotatedX / region.radiusX();
        double normalizedZ = rotatedZ / region.radiusZ();

        return Math.sqrt(
                normalizedX * normalizedX
                        + normalizedZ * normalizedZ
        );
    }

    private static double fractalNoise(
            double x,
            double z,
            long seed
    ) {
        double first = valueNoise(x, z, seed);

        double second = valueNoise(
                x * 2.0,
                z * 2.0,
                seed + 0x9E3779B97F4A7C15L
        );

        double third = valueNoise(
                x * 4.0,
                z * 4.0,
                seed + 0xC2B2AE3D27D4EB4FL
        );

        return first * 0.57
                + second * 0.29
                + third * 0.14;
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
}
