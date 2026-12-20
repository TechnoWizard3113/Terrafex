package com.terrafex.terrafexmod.boundary;

import com.terrafex.terrafexmod.config.WorldBoundaryConfig;
import com.terrafex.terrafexmod.config.WorldBoundaryMode;

public class WorldBoundaryCalculator {

    private final WorldBoundaryConfig config;

    private final int spawnX;
    private final int spawnZ;

    public WorldBoundaryCalculator(
            WorldBoundaryConfig config,
            int spawnX,
            int spawnZ
    ) {
        if (config == null) {
            throw new IllegalArgumentException(
                    "Boundary configuration cannot be null."
            );
        }

        this.config = config;
        this.spawnX = spawnX;
        this.spawnZ = spawnZ;
    }

    public WorldBoundaryZone classify(int blockX, int blockZ) {

        long distance = distanceFromSpawn(blockX, blockZ);

        if (distance <= config.terrainRadius()) {
            return WorldBoundaryZone.TERRAFEX;
        }

        if (distance <= config.radiusBlocks()) {
            return WorldBoundaryZone.BOUNDARY_OCEAN;
        }

        if (config.mode() == WorldBoundaryMode.OPEN) {
            return WorldBoundaryZone.VANILLA;
        }

        return WorldBoundaryZone.OUTSIDE_WORLD;
    }

    public long distanceFromSpawn(int blockX, int blockZ) {

        long deltaX = (long) blockX - spawnX;
        long deltaZ = (long) blockZ - spawnZ;

        return Math.max(
                Math.abs(deltaX),
                Math.abs(deltaZ)
        );
    }
}