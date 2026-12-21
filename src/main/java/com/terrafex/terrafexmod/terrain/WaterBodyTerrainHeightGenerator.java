package com.terrafex.terrafexmod.terrain;

import com.terrafex.terrafexmod.geography.GeographicRegion;
import com.terrafex.terrafexmod.lakes.WaterBodyLevel;
import com.terrafex.terrafexmod.lakes.WaterBodyType;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

public final class WaterBodyTerrainHeightGenerator
        implements TerrainHeightSampler {

    private static final double LAKE_MAXIMUM_DEPTH = 12.0;
    private static final double INLAND_SEA_MAXIMUM_DEPTH = 30.0;
    private static final double MINIMUM_DEPTH = 2.0;

    private final TerrainHeightSampler baseTerrain;
    private final List<WaterBodyLevel> waterBodyLevels;

    public WaterBodyTerrainHeightGenerator(
            TerrainHeightSampler baseTerrain,
            List<WaterBodyLevel> waterBodyLevels
    ) {
        if (baseTerrain == null) {
            throw new IllegalArgumentException(
                    "Base terrain sampler cannot be null."
            );
        }

        if (waterBodyLevels == null) {
            throw new IllegalArgumentException(
                    "Water body levels cannot be null."
            );
        }

        if (waterBodyLevels.stream().anyMatch(level -> level == null)) {
            throw new IllegalArgumentException(
                    "Water body levels cannot contain null values."
            );
        }

        this.baseTerrain = baseTerrain;
        this.waterBodyLevels = List.copyOf(waterBodyLevels);
    }

    @Override
    public OptionalInt surfaceHeightAt(
            int blockX,
            int blockZ
    ) {
        OptionalInt originalHeight =
                baseTerrain.surfaceHeightAt(blockX, blockZ);

        if (originalHeight.isEmpty()) {
            return OptionalInt.empty();
        }

        Optional<BodySample> bodySample =
                findWaterBody(blockX, blockZ);

        if (bodySample.isEmpty()) {
            return originalHeight;
        }

        BodySample sample = bodySample.get();

        double maximumDepth = maximumDepth(
                sample.level().waterBody().type()
        );

        double depth = MINIMUM_DEPTH
                + (maximumDepth - MINIMUM_DEPTH)
                * (1.0 - smoothStep(sample.normalizedDistance()));

        double targetFloor =
                sample.level().surfaceHeight() - depth;

        int carvedHeight = (int) Math.round(
                Math.min(originalHeight.getAsInt(), targetFloor)
        );

        return OptionalInt.of(carvedHeight);
    }

    public OptionalInt waterSurfaceHeightAt(
            int blockX,
            int blockZ
    ) {
        if (baseTerrain.surfaceHeightAt(blockX, blockZ).isEmpty()) {
            return OptionalInt.empty();
        }

        return findWaterBody(blockX, blockZ)
                .map(sample -> OptionalInt.of(
                        sample.level().surfaceHeight()
                ))
                .orElseGet(OptionalInt::empty);
    }

    private Optional<BodySample> findWaterBody(
            int blockX,
            int blockZ
    ) {
        BodySample nearest = null;

        for (WaterBodyLevel level : waterBodyLevels) {

            double normalizedDistance = normalizedDistance(
                    level.waterBody().region(),
                    blockX,
                    blockZ
            );

            if (normalizedDistance > 1.0) {
                continue;
            }

            if (
                    nearest == null
                            || normalizedDistance < nearest.normalizedDistance()
            ) {
                nearest = new BodySample(
                        level,
                        normalizedDistance
                );
            }
        }

        return Optional.ofNullable(nearest);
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

    private static double maximumDepth(WaterBodyType type) {
        return switch (type) {
            case LAKE -> LAKE_MAXIMUM_DEPTH;
            case INLAND_SEA -> INLAND_SEA_MAXIMUM_DEPTH;
        };
    }

    private static double smoothStep(double value) {
        double clamped = Math.max(
                0.0,
                Math.min(1.0, value)
        );

        return clamped * clamped * (3.0 - 2.0 * clamped);
    }

    private record BodySample(
            WaterBodyLevel level,
            double normalizedDistance
    ) {
    }
}
