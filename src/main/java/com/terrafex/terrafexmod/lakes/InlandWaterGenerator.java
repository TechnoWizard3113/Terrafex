package com.terrafex.terrafexmod.lakes;

import com.terrafex.terrafexmod.config.WorldConfig;
import com.terrafex.terrafexmod.geography.CoastlineGenerator;
import com.terrafex.terrafexmod.geography.GeographicRegion;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public final class InlandWaterGenerator {

    private static final double MINIMUM_SEA_CONTINENT_RADIUS = 8000.0;

    private static final int MAX_PLACEMENT_ATTEMPTS = 48;
    private static final int COASTLINE_SAMPLE_COUNT = 16;

    private static final double MAX_CENTER_OFFSET = 0.48;

    private static final double MIN_LAKE_RADIUS_FACTOR = 0.02;
    private static final double MAX_LAKE_RADIUS_FACTOR = 0.04;

    private static final double MIN_SEA_RADIUS_FACTOR = 0.08;
    private static final double MAX_SEA_RADIUS_FACTOR = 0.12;

    private static final double MINIMUM_LAND_STRENGTH = 0.08;

    private static final int FIRST_WATER_REGION_ID = 1_000_000;

    private final long seed;
    private final List<GeographicRegion> continents;

    private final CoastlineGenerator coastlineGenerator =
            new CoastlineGenerator();

    public InlandWaterGenerator(
            WorldConfig config,
            List<GeographicRegion> continents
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
    }

    public List<WaterBody> generate() {
        List<WaterBody> waterBodies = new ArrayList<>();

        int nextRegionId = FIRST_WATER_REGION_ID;

        for (GeographicRegion continent : continents) {
            if (
                    continent.type()
                            != GeographicRegion.RegionType.CONTINENT
            ) {
                continue;
            }

            Random random = new Random(
                    mixSeed(seed, continent.id())
            );

            List<WaterBody> continentWaterBodies =
                    new ArrayList<>();

            double smallestRadius = Math.min(
                    continent.radiusX(),
                    continent.radiusZ()
            );

            if (smallestRadius >= MINIMUM_SEA_CONTINENT_RADIUS) {
                Optional<WaterBody> sea = createWaterBody(
                        continent,
                        WaterBodyType.INLAND_SEA,
                        random,
                        nextRegionId++,
                        smallestRadius,
                        continentWaterBodies
                );

                sea.ifPresent(continentWaterBodies::add);
            }

            int lakeCount = 1 + random.nextInt(3);

            for (int i = 0; i < lakeCount; i++) {
                Optional<WaterBody> lake = createWaterBody(
                        continent,
                        WaterBodyType.LAKE,
                        random,
                        nextRegionId++,
                        smallestRadius,
                        continentWaterBodies
                );

                lake.ifPresent(continentWaterBodies::add);
            }

            waterBodies.addAll(continentWaterBodies);
        }

        return List.copyOf(waterBodies);
    }

    private Optional<WaterBody> createWaterBody(
            GeographicRegion continent,
            WaterBodyType type,
            Random random,
            int regionId,
            double smallestRadius,
            List<WaterBody> existingWaterBodies
    ) {
        double sizeFactor = switch (type) {
            case LAKE -> randomBetween(
                    random,
                    MIN_LAKE_RADIUS_FACTOR,
                    MAX_LAKE_RADIUS_FACTOR
            );

            case INLAND_SEA -> randomBetween(
                    random,
                    MIN_SEA_RADIUS_FACTOR,
                    MAX_SEA_RADIUS_FACTOR
            );
        };

        double radiusX = smallestRadius * sizeFactor;

        double radiusRatio = randomBetween(
                random,
                0.75,
                1.25
        );

        double radiusZ = radiusX * radiusRatio;

        double rotation = continent.rotation()
                + random.nextDouble() * Math.PI;

        for (int attempt = 0; attempt < MAX_PLACEMENT_ATTEMPTS; attempt++) {

            double angle = random.nextDouble() * Math.PI * 2.0;

            double distance = Math.sqrt(random.nextDouble())
                    * MAX_CENTER_OFFSET;

            double localX = Math.cos(angle)
                    * distance
                    * continent.radiusX();

            double localZ = Math.sin(angle)
                    * distance
                    * continent.radiusZ();

            double continentCos = Math.cos(continent.rotation());
            double continentSin = Math.sin(continent.rotation());

            double centerX = continent.centerX()
                    + localX * continentCos
                    - localZ * continentSin;

            double centerZ = continent.centerZ()
                    + localX * continentSin
                    + localZ * continentCos;

            GeographicRegion waterRegion =
                    new GeographicRegion(
                            regionId,
                            regionTypeFor(type),
                            centerX,
                            centerZ,
                            radiusX,
                            radiusZ,
                            rotation
                    );

            if (!isInsideLand(continent, waterRegion)) {
                continue;
            }

            WaterBody candidate = new WaterBody(
                    waterRegion,
                    type
            );

            if (overlapsExisting(candidate, existingWaterBodies)) {
                continue;
            }

            return Optional.of(candidate);
        }

        return Optional.empty();
    }

    private boolean isInsideLand(
            GeographicRegion continent,
            GeographicRegion waterRegion
    ) {
        double cos = Math.cos(waterRegion.rotation());
        double sin = Math.sin(waterRegion.rotation());

        for (
                int sample = 0;
                sample < COASTLINE_SAMPLE_COUNT;
                sample++
        ) {
            double angle = Math.PI * 2.0
                    * sample / COASTLINE_SAMPLE_COUNT;

            double localX = Math.cos(angle)
                    * waterRegion.radiusX();

            double localZ = Math.sin(angle)
                    * waterRegion.radiusZ();

            double worldX = waterRegion.centerX()
                    + localX * cos
                    - localZ * sin;

            double worldZ = waterRegion.centerZ()
                    + localX * sin
                    + localZ * cos;

            double landStrength =
                    coastlineGenerator.landStrengthAt(
                            continent,
                            worldX,
                            worldZ,
                            seed
                    );

            if (landStrength < MINIMUM_LAND_STRENGTH) {
                return false;
            }
        }

        double centerLandStrength =
                coastlineGenerator.landStrengthAt(
                        continent,
                        waterRegion.centerX(),
                        waterRegion.centerZ(),
                        seed
                );

        return centerLandStrength >= MINIMUM_LAND_STRENGTH;
    }

    private static boolean overlapsExisting(
            WaterBody candidate,
            List<WaterBody> existing
    ) {
        for (WaterBody other : existing) {
            double distance = Math.hypot(
                    candidate.region().centerX()
                            - other.region().centerX(),
                    candidate.region().centerZ()
                            - other.region().centerZ()
            );

            double candidateRadius = Math.max(
                    candidate.region().radiusX(),
                    candidate.region().radiusZ()
            );

            double otherRadius = Math.max(
                    other.region().radiusX(),
                    other.region().radiusZ()
            );

            if (distance < candidateRadius + otherRadius) {
                return true;
            }
        }

        return false;
    }

    private static GeographicRegion.RegionType regionTypeFor(
            WaterBodyType type
    ) {
        return switch (type) {
            case LAKE -> GeographicRegion.RegionType.LAKE;
            case INLAND_SEA ->
                    GeographicRegion.RegionType.INLAND_SEA;
        };
    }

    private static double randomBetween(
            Random random,
            double minimum,
            double maximum
    ) {
        return minimum
                + random.nextDouble() * (maximum - minimum);
    }

    private static long mixSeed(long seed, int regionId) {
        long value = seed
                ^ ((long) regionId * 0x9E3779B97F4A7C15L);

        value = (value ^ (value >>> 30))
                * 0xBF58476D1CE4E5B9L;

        value = (value ^ (value >>> 27))
                * 0x94D049BB133111EBL;

        return value ^ (value >>> 31);
    }
}
