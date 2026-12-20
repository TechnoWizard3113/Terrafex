package com.terrafex.terrafexmod.rivers;

public record RiverProfile(
        double distanceToCenterline,
        double widthBlocks,
        double depthBlocks,
        double flowAccumulation
) {

    public RiverProfile {
        if (
                !Double.isFinite(distanceToCenterline)
                        || distanceToCenterline < 0.0
        ) {
            throw new IllegalArgumentException(
                    "River distance must be finite and nonnegative."
            );
        }

        if (!Double.isFinite(widthBlocks) || widthBlocks <= 0.0) {
            throw new IllegalArgumentException(
                    "River width must be positive and finite."
            );
        }

        if (!Double.isFinite(depthBlocks) || depthBlocks <= 0.0) {
            throw new IllegalArgumentException(
                    "River depth must be positive and finite."
            );
        }

        if (
                !Double.isFinite(flowAccumulation)
                        || flowAccumulation <= 0.0
        ) {
            throw new IllegalArgumentException(
                    "Flow accumulation must be positive and finite."
            );
        }
    }
}
