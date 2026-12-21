package com.terrafex.terrafexmod.terrain;

import com.terrafex.terrafexmod.boundary.WorldBoundaryCalculator;
import com.terrafex.terrafexmod.boundary.WorldBoundaryZone;
import com.terrafex.terrafexmod.config.WorldConfig;
import com.terrafex.terrafexmod.geography.CoastlineGenerator;
import com.terrafex.terrafexmod.geography.GeographicRegion;
import com.terrafex.terrafexmod.mountains.MountainRangeGenerator;
import com.terrafex.terrafexmod.mountains.MountainTerrainGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

public final class TerrainHeightGenerator implements TerrainHeightSampler {

    public static final int SEA_LEVEL = 63;

    private static final int MIN_LAND_HEIGHT = SEA_LEVEL + 3;
    private static final int MAX_SURFACE_HEIGHT = 256;

    /*
     * Broad continental terrain remains relatively low.
     * Mountain ranges add their elevation separately.
     */
    private static final double BASE_LAND_RISE = 3.0;
    private static final double COASTAL_ELEVATION_RISE = 8.0;

    private static final double BROAD_RELIEF = 10.0;
    private static final double REGIONAL_RELIEF = 5.0;
    private static final double LOCAL_RELIEF = 2.5;
    private static final double DETAIL_RELIEF = 1.0;

    private static final double COASTAL_TRANSITION_STRENGTH = 0.45;

    private static final double MAX_MOUNTAIN_RISE = 135.0;
    private static final double MOUNTAIN_SHAPE_POWER = 1.25;

    private static final double SPAWN_MOUNTAIN_CLEARANCE = 3000.0;

    private static final long BROAD_NOISE_SALT =
            0x9E3779B97F4A7C15L;

    private static final long REGIONAL_NOISE_SALT =
            0xC2B2AE3D27D4EB4FL;

    private static final long LOCAL_NOISE_SALT =
            0x165667B19E3779F9L;

    private static final long DETAIL_NOISE_SALT =
            0xD6E8FEB86659FD93L;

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

        if (continents.stream().anyMatch(region -> region == null)) {
            throw new IllegalArgumentException(
                    "Continents cannot contain null regions."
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

        List<GeographicRegion> generatedRanges =
                rangeGenerator.generate(this.continents);

        this.mountainRanges = removeRangesNearSpawn(
                generatedRanges
        );

        this.mountainTerrainGenerator =
                new MountainTerrainGenerator();
    }

    @Override
    public OptionalInt surfaceHeightAt(
            int blockX,
            int blockZ
    ) {
        WorldBoundaryZone zone =
                boundaryCalculator.classify(blockX, blockZ);

        if (
                zone == WorldBoundaryZone.VANILLA
                        || zone == WorldBoundaryZone.OUTSIDE_WORLD
        ) {
            return OptionalInt.empty();
        }

        if (zone == WorldBoundaryZone.BOUNDARY_OCEAN) {
            return OptionalInt.of(SEA_LEVEL);
        }

        double localX = (double) blockX - spawnX;
        double localZ = (double) blockZ - spawnZ;

        double landStrength = calculateLandStrength(
                localX,
                localZ
        );

        if (landStrength <= 0.0) {
            return OptionalInt.of(SEA_LEVEL);
        }

        double coastalTransition = smoothStep(
                clamp(
                        landStrength / COASTAL_TRANSITION_STRENGTH,
                        0.0,
                        1.0
                )
        );

        /*
         * Continental land elevation no longer depends on distance
         * from the center of the continent.
         *
         * Instead, broad and regional noise creates rolling
         * lowlands, plateaus, and hills.
         */
        double broadNoise = valueNoise(
                localX / 6500.0,
                localZ / 6500.0,
                seed ^ BROAD_NOISE_SALT
        );

        double regionalNoise = valueNoise(
                localX / 2400.0,
                localZ / 2400.0,
                seed ^ REGIONAL_NOISE_SALT
        );

        double localNoise = valueNoise(
                localX / 700.0,
                localZ / 700.0,
                seed ^ LOCAL_NOISE_SALT
        );

        double detailNoise = valueNoise(
                localX / 180.0,
                localZ / 180.0,
                seed ^ DETAIL_NOISE_SALT
        );

        /*
         * Terrain variation grows gradually away from the coastline.
         * This avoids a sudden jump from sea level to a high plateau.
         */
        double reliefMultiplier =
                0.25 + 0.75 * coastalTransition;

        double terrainRelief =
                (
                        broadNoise * BROAD_RELIEF
                                + regionalNoise * REGIONAL_RELIEF
                                + localNoise * LOCAL_RELIEF
                                + detailNoise * DETAIL_RELIEF
                ) * reliefMultiplier;

        double landElevation =
                BASE_LAND_RISE
                        + COASTAL_ELEVATION_RISE * coastalTransition
                        + terrainRelief;

        landElevation = Math.max(
                3.0,
                landElevation
        );

        /*
         * Mountain elevation is an independent layer.
         * The continental landmass itself stays relatively low.
         */
        double mountainStrength = calculateMountainStrength(
                localX,
                localZ
        );

        double mountainElevation =
                MAX_MOUNTAIN_RISE
                        * Math.pow(
                        mountainStrength,
                        MOUNTAIN_SHAPE_POWER
                );

        double totalElevation =
                landElevation + mountainElevation;

        int surfaceHeight = SEA_LEVEL
                + (int) Math.round(totalElevation);

        surfaceHeight = Math.max(
                MIN_LAND_HEIGHT,
                Math.min(MAX_SURFACE_HEIGHT, surfaceHeight)
        );

        return OptionalInt.of(surfaceHeight);
    }

    private double calculateLandStrength(
            double localX,
            double localZ
    ) {
        double maximumStrength = 0.0;

        for (GeographicRegion continent : continents) {

            double strength = coastlineGenerator.landStrengthAt(
                    continent,
                    localX,
                    localZ,
                    seed
            );

            maximumStrength = Math.max(
                    maximumStrength,
                    strength
            );
        }

        return clamp(maximumStrength, 0.0, 1.0);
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

        return clamp(maximumStrength, 0.0, 1.0);
    }

    /*
     * Prevents a mountain range from occupying the protected
     * starting area around world spawn.
     *
     * Coordinates in the geographical generators are relative
     * to the world spawn.
     */
    private static List<GeographicRegion> removeRangesNearSpawn(
            List<GeographicRegion> ranges
    ) {
        if (ranges == null || ranges.isEmpty()) {
            return List.of();
        }

        List<GeographicRegion> filtered =
                new ArrayList<>(ranges.size());

        for (GeographicRegion range : ranges) {

            double dx = -range.centerX();
            double dz = -range.centerZ();

            double cos = Math.cos(range.rotation());
            double sin = Math.sin(range.rotation());

            double rotatedX = dx * cos + dz * sin;
            double rotatedZ = -dx * sin + dz * cos;

            double protectedRadiusX =
                    range.radiusX() + SPAWN_MOUNTAIN_CLEARANCE;

            double protectedRadiusZ =
                    range.radiusZ() + SPAWN_MOUNTAIN_CLEARANCE;

            double normalizedX =
                    rotatedX / protectedRadiusX;

            double normalizedZ =
                    rotatedZ / protectedRadiusZ;

            double distance = Math.sqrt(
                    normalizedX * normalizedX
                            + normalizedZ * normalizedZ
            );

            if (distance > 1.0) {
                filtered.add(range);
            }
        }

        return List.copyOf(filtered);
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

    private static long latticeNoise(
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

        return value;
    }

    private static double randomUnit(long value) {
        return (value >>> 11) * 0x1.0p-53;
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
