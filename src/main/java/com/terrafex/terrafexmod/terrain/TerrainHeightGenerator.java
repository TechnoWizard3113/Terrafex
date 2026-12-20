package com.terrafex.terrafexmod.terrain;

import com.terrafex.terrafexmod.boundary.WorldBoundaryCalculator;
import com.terrafex.terrafexmod.boundary.WorldBoundaryZone;
import com.terrafex.terrafexmod.config.WorldConfig;
import com.terrafex.terrafexmod.geography.CoastlineGenerator;
import com.terrafex.terrafexmod.geography.GeographicRegion;
import com.terrafex.terrafexmod.mountains.MountainRangeGenerator;
import com.terrafex.terrafexmod.mountains.MountainTerrainGenerator;

import java.util.List;
import java.util.OptionalInt;

public final class TerrainHeightGenerator implements TerrainHeightSampler {

    public static final int SEA_LEVEL = 63;

    private static final double MAX_LAND_ELEVATION = 210.0;
    private static final double MAX_MOUNTAIN_RISE = 90.0;
    private static final int MAX_SURFACE_HEIGHT = 300;

    private static final long TERRAIN_NOISE_SALT =
            0xC2B2AE3D27D4EB4FL;

    private final long seed;

    private final List<GeographicRegion> continents;
    private final List<GeographicRegion> mountainRanges;

    private final WorldBoundaryCalculator boundaryCalculator;
    private final CoastlineGenerator coastlineGenerator;
    private final MountainTerrainGenerator mountainTerrainGenerator;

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

        this.coastlineGenerator = new CoastlineGenerator();

        MountainRangeGenerator rangeGenerator =
                new MountainRangeGenerator(config);

        this.mountainRanges =
                rangeGenerator.generate(this.continents);

        this.mountainTerrainGenerator =
                new MountainTerrainGenerator();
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

        for (GeographicRegion continent : continents) {

            double landStrength =
                    coastlineGenerator.landStrengthAt(
                            continent,
                            localX,
                            localZ,
                            seed
                    );

            maximumLandStrength = Math.max(
                    maximumLandStrength,
                    landStrength
            );
        }

        if (maximumLandStrength <= 0.0) {
            return OptionalInt.of(SEA_LEVEL);
        }

        double strength =
                Math.min(1.0, maximumLandStrength);

        double smoothedStrength = smooth(strength);

        double baseElevation =
                MAX_LAND_ELEVATION
                        * Math.pow(smoothedStrength, 0.72);

        double mountainStrength =
                calculateMountainStrength(localX, localZ);

        double mountainElevation =
                MAX_MOUNTAIN_RISE
                        * mountainStrength
                        * smoothedStrength;

        double terrainNoise = fractalNoise(
                localX / 400.0,
                localZ / 400.0,
                seed ^ TERRAIN_NOISE_SALT
        );

        double relief = terrainNoise
                * (3.0 + 24.0 * smoothedStrength);

        double elevation = Math.max(
                0.0,
                baseElevation
                        + mountainElevation
                        + relief
        );

        int surfaceHeight = SEA_LEVEL
                + (int) Math.round(elevation);

        return OptionalInt.of(
                Math.min(MAX_SURFACE_HEIGHT, surfaceHeight)
        );
    }

    private double calculateMountainStrength(
            double x,
            double z
    ) {
        double maximumStrength = 0.0;

        for (GeographicRegion range : mountainRanges) {

            double strength =
                    mountainTerrainGenerator.elevationStrengthAt(
                            range,
                            x,
                            z,
                            seed
                    );

            maximumStrength = Math.max(
                    maximumStrength,
                    strength
            );
        }

        return maximumStrength;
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
