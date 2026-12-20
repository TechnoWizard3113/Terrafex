package com.terrafex.terrafexmod.biomes;

import com.terrafex.terrafexmod.climate.ClimateData;
import com.terrafex.terrafexmod.config.WorldConfig;

public final class BiomeGenerator {

    private final BiomeDistributionGenerator distributionGenerator;
    private final BiomeClassifier classifier;

    public BiomeGenerator(WorldConfig config) {
        if (config == null) {
            throw new IllegalArgumentException(
                    "World configuration cannot be null."
            );
        }

        this.distributionGenerator =
                new BiomeDistributionGenerator(config);

        this.classifier = new BiomeClassifier();
    }

    public BiomeType biomeAt(
            int blockX,
            int blockZ,
            int surfaceHeight,
            ClimateData climate
    ) {
        if (climate == null) {
            throw new IllegalArgumentException(
                    "Climate data cannot be null."
            );
        }

        BiomeFamily family =
                distributionGenerator.familyAt(blockX, blockZ);

        return classifier.classify(
                climate,
                surfaceHeight,
                family
        );
    }

    public BiomeFamily familyAt(int blockX, int blockZ) {
        return distributionGenerator.familyAt(blockX, blockZ);
    }
}
