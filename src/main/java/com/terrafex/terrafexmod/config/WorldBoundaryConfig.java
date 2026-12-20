package com.terrafex.terrafexmod.config;

public record WorldBoundaryConfig(
        int radiusBlocks,
        int oceanWidthBlocks,
        WorldBoundaryMode mode
) {

    public WorldBoundaryConfig {
        if (radiusBlocks <= 0) {
            throw new IllegalArgumentException(
                    "World radius must be greater than zero."
            );
        }

        if (oceanWidthBlocks <= 0) {
            throw new IllegalArgumentException(
                    "Boundary ocean width must be greater than zero."
            );
        }

        if (oceanWidthBlocks >= radiusBlocks) {
            throw new IllegalArgumentException(
                    "Boundary ocean must be narrower than the world radius."
            );
        }

        if (mode == null) {
            throw new IllegalArgumentException(
                    "World boundary mode cannot be null."
            );
        }
    }

    public static WorldBoundaryConfig defaultConfig() {
        return new WorldBoundaryConfig(
                20000,
                2048,
                WorldBoundaryMode.CONTAINED
        );
    }

    public int terrainRadius() {
        return radiusBlocks - oceanWidthBlocks;
    }

    public double worldBorderDiameter() {
        return radiusBlocks * 2.0;
    }
}