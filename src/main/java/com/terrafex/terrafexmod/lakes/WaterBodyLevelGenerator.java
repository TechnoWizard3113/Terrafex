package com.terrafex.terrafexmod.lakes;

import com.terrafex.terrafexmod.geography.GeographicRegion;
import com.terrafex.terrafexmod.terrain.TerrainHeightSampler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

public final class WaterBodyLevelGenerator {

    private static final int SEA_LEVEL = 63;
    private static final int RIM_SAMPLE_COUNT = 32;
    private static final double RIM_DISTANCE_FACTOR = 1.10;
    private static final int RIM_CLEARANCE = 2;

    private final TerrainHeightSampler terrainSampler;

    public WaterBodyLevelGenerator(
            TerrainHeightSampler terrainSampler
    ) {
        if (terrainSampler == null) {
            throw new IllegalArgumentException(
                    "Terrain sampler cannot be null."
            );
        }

        this.terrainSampler = terrainSampler;
    }

    public List<WaterBodyLevel> generate(
            List<WaterBody> waterBodies
    ) {
        if (waterBodies == null) {
            throw new IllegalArgumentException(
                    "Water bodies cannot be null."
            );
        }

        List<WaterBodyLevel> levels = new ArrayList<>();

        for (WaterBody waterBody : waterBodies) {
            if (waterBody == null) {
                throw new IllegalArgumentException(
                        "Water body list cannot contain null values."
                );
            }

            Optional<WaterBodyLevel> level = calculateLevel(waterBody);

            level.ifPresent(levels::add);
        }

        return List.copyOf(levels);
    }

    public Optional<WaterBodyLevel> calculateLevel(
            WaterBody waterBody
    ) {
        if (waterBody == null) {
            throw new IllegalArgumentException(
                    "Water body cannot be null."
            );
        }

        GeographicRegion region = waterBody.region();

        double rotationCos = Math.cos(region.rotation());
        double rotationSin = Math.sin(region.rotation());

        int lowestRimHeight = Integer.MAX_VALUE;

        for (int sample = 0; sample < RIM_SAMPLE_COUNT; sample++) {

            double angle = Math.PI * 2.0
                    * sample / RIM_SAMPLE_COUNT;

            double localX = Math.cos(angle)
                    * region.radiusX()
                    * RIM_DISTANCE_FACTOR;

            double localZ = Math.sin(angle)
                    * region.radiusZ()
                    * RIM_DISTANCE_FACTOR;

            double worldX = region.centerX()
                    + localX * rotationCos
                    - localZ * rotationSin;

            double worldZ = region.centerZ()
                    + localX * rotationSin
                    + localZ * rotationCos;

            OptionalInt height = terrainSampler.surfaceHeightAt(
                    checkedCoordinate(worldX),
                    checkedCoordinate(worldZ)
            );

            if (height.isEmpty() || height.getAsInt() <= SEA_LEVEL) {
                return Optional.empty();
            }

            lowestRimHeight = Math.min(
                    lowestRimHeight,
                    height.getAsInt()
            );
        }

        long calculatedSurface =
                (long) lowestRimHeight - RIM_CLEARANCE;

        if (
                calculatedSurface <= SEA_LEVEL
                        || calculatedSurface > Integer.MAX_VALUE
        ) {
            return Optional.empty();
        }

        return Optional.of(
                new WaterBodyLevel(
                        waterBody,
                        (int) calculatedSurface
                )
        );
    }

    private static int checkedCoordinate(double coordinate) {
        if (!Double.isFinite(coordinate)) {
            throw new IllegalArgumentException(
                    "Water body coordinate must be finite."
            );
        }

        long rounded = Math.round(coordinate);

        if (
                rounded < Integer.MIN_VALUE
                        || rounded > Integer.MAX_VALUE
        ) {
            throw new IllegalArgumentException(
                    "Water body coordinate exceeds block limits."
            );
        }

        return (int) rounded;
    }
}
