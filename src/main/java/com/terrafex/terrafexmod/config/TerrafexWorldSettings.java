package com.terrafex.terrafexmod.config;

public record TerrafexWorldSettings(
        int oceanCoveragePercent,
        int continentCount,
        int islandFrequencyPercent,
        int mountainCoveragePercent,
        BiomeMix biomeMix,
        int generatedRegionRadiusBlocks
) {

    public enum BiomeMix {

        BALANCED(35, 15, 40, 10),
        FOREST_HEAVY(50, 10, 30, 10),
        ARID(15, 45, 30, 10),
        COLD(20, 10, 30, 40);

        private final int forest;
        private final int desert;
        private final int grassland;
        private final int tundra;

        BiomeMix(
                int forest,
                int desert,
                int grassland,
                int tundra
        ) {
            this.forest = forest;
            this.desert = desert;
            this.grassland = grassland;
            this.tundra = tundra;
        }

        public int forestPercent() {
            return forest;
        }

        public int desertPercent() {
            return desert;
        }

        public int grasslandPercent() {
            return grassland;
        }

        public int tundraPercent() {
            return tundra;
        }

        public String displayName() {
            return switch (this) {
                case BALANCED -> "Balanced";
                case FOREST_HEAVY -> "Forest-heavy";
                case ARID -> "Arid";
                case COLD -> "Cold";
            };
        }
    }

    public TerrafexWorldSettings {
        if (oceanCoveragePercent < 20 || oceanCoveragePercent > 80) {
            throw new IllegalArgumentException(
                    "Ocean coverage must be between 20 and 80 percent."
            );
        }

        if (continentCount < 1 || continentCount > 12) {
            throw new IllegalArgumentException(
                    "Continent count must be between 1 and 12."
            );
        }

        if (islandFrequencyPercent < 0 || islandFrequencyPercent > 50) {
            throw new IllegalArgumentException(
                    "Island frequency must be between 0 and 50 percent."
            );
        }

        if (mountainCoveragePercent < 0 || mountainCoveragePercent > 50) {
            throw new IllegalArgumentException(
                    "Mountain coverage must be between 0 and 50 percent."
            );
        }

        if (biomeMix == null) {
            throw new IllegalArgumentException(
                    "Biome mix cannot be null."
            );
        }

        if (
                generatedRegionRadiusBlocks < 10_000
                        || generatedRegionRadiusBlocks > 100_000
        ) {
            throw new IllegalArgumentException(
                    "Generated region radius must be between 10,000 and 100,000 blocks."
            );
        }
    }

    public static TerrafexWorldSettings defaults() {
        return new TerrafexWorldSettings(
                55,
                1,
                20,
                12,
                BiomeMix.BALANCED,
                50_000
        );
    }

    public double oceanCoverage() {
        return oceanCoveragePercent;
    }

    public double islandFrequency() {
        return islandFrequencyPercent;
    }

    public double mountainCoverage() {
        return mountainCoveragePercent;
    }

    public double forestCoverage() {
        return biomeMix.forestPercent();
    }

    public double desertCoverage() {
        return biomeMix.desertPercent();
    }

    public double grasslandCoverage() {
        return biomeMix.grasslandPercent();
    }

    public double tundraCoverage() {
        return biomeMix.tundraPercent();
    }
}
