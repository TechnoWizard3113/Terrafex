
package com.terrafex.terrafexmod.config;

public record WorldConfig(
        long seed,

        double oceanCoverage,
        int continentCount,
        ContinentalDistribution continentalDistribution,
        WorldBoundaryConfig boundaryConfig,
        double islandFrequency,

        double mountainCoverage,

        double forestCoverage,
        double desertCoverage,
        double grasslandCoverage,
        double tundraCoverage
) {

    public WorldConfig {
        validatePercentage(oceanCoverage, "Ocean coverage");
        validatePercentage(islandFrequency, "Island frequency");
        validatePercentage(mountainCoverage, "Mountain coverage");

        validatePercentage(forestCoverage, "Forest coverage");
        validatePercentage(desertCoverage, "Desert coverage");
        validatePercentage(grasslandCoverage, "Grassland coverage");
        validatePercentage(tundraCoverage, "Tundra coverage");

        if (continentCount < 1) {
            throw new IllegalArgumentException(
                    "Continent count must be at least 1."
            );
        }

        if (continentalDistribution == null) {
            throw new IllegalArgumentException(
                    "Continental distribution cannot be null."
            );
        }

        if (boundaryConfig == null) {
            throw new IllegalArgumentException(
                    "World boundary configuration cannot be null."
            );
        }

        double biomeTotal =
                forestCoverage
                        + desertCoverage
                        + grasslandCoverage
                        + tundraCoverage;

        if (Math.abs(biomeTotal - 100.0) > 0.0001) {
            throw new IllegalArgumentException(
                    "Land biome percentages must total 100%. Got: "
                            + biomeTotal
            );
        }
    }

    private static void validatePercentage(
            double value,
            String name
    ) {
        if (!Double.isFinite(value) || value < 0 || value > 100) {
            throw new IllegalArgumentException(
                    name + " must be between 0 and 100."
            );
        }
    }

    public static WorldConfig defaultConfig(long seed) {
        return new WorldConfig(
                seed,
                55.0,
                5,
                ContinentalDistribution.HYBRID,
                WorldBoundaryConfig.defaultConfig(),
                20.0,
                12.0,
                35.0,
                15.0,
                40.0,
                10.0
        );
    }
}
