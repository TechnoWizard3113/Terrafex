package com.terrafex.terrafexmod.rivers;

@FunctionalInterface
public interface RiverDepthSampler {

    double riverDepthAt(int blockX, int blockZ);
}
