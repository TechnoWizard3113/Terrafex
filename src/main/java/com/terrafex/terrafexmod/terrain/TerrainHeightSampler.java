package com.terrafex.terrafexmod.terrain;

import java.util.OptionalInt;

@FunctionalInterface
public interface TerrainHeightSampler {

    OptionalInt surfaceHeightAt(int blockX, int blockZ);
}
