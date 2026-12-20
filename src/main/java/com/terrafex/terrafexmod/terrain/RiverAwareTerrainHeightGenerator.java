package com.terrafex.terrafexmod.terrain;

import com.terrafex.terrafexmod.rivers.RiverDepthSampler;

import java.util.OptionalInt;

public final class RiverAwareTerrainHeightGenerator
        implements TerrainHeightSampler {

    private static final int SEA_LEVEL = 63;

    private final TerrainHeightSampler baseTerrain;
    private final RiverDepthSampler riverDepthSampler;

    public RiverAwareTerrainHeightGenerator(
            TerrainHeightSampler baseTerrain,
            RiverDepthSampler riverDepthSampler
    ) {
        if (baseTerrain == null) {
            throw new IllegalArgumentException(
                    "Base terrain sampler cannot be null."
            );
        }

        if (riverDepthSampler == null) {
            throw new IllegalArgumentException(
                    "River depth sampler cannot be null."
            );
        }

        this.baseTerrain = baseTerrain;
        this.riverDepthSampler = riverDepthSampler;
    }

    @Override
    public OptionalInt surfaceHeightAt(
            int blockX,
            int blockZ
    ) {
        OptionalInt baseHeight =
                baseTerrain.surfaceHeightAt(blockX, blockZ);

        if (baseHeight.isEmpty()) {
            return OptionalInt.empty();
        }

        int originalHeight = baseHeight.getAsInt();

        if (originalHeight <= SEA_LEVEL) {
            return baseHeight;
        }

        double riverDepth =
                riverDepthSampler.riverDepthAt(blockX, blockZ);

        if (!Double.isFinite(riverDepth) || riverDepth < 0.0) {
            throw new IllegalStateException(
                    "River depth must be finite and nonnegative."
            );
        }

        double carvedHeight = Math.max(
                SEA_LEVEL + 1.0,
                originalHeight - riverDepth
        );

        return OptionalInt.of((int) Math.round(carvedHeight));
    }
}
