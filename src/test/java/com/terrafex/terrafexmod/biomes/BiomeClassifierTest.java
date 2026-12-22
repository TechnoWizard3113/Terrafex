package com.terrafex.terrafexmod.biomes;

import com.terrafex.terrafexmod.climate.ClimateData;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BiomeClassifierTest {

    private final BiomeClassifier classifier = new BiomeClassifier();

    @Test
    void identifiesOcean() {
        assertEquals(
                BiomeType.OCEAN,
                classifier.classify(climate(15.0, 800.0), 63)
        );
    }

    @Test
    void identifiesTundra() {
        assertEquals(
                BiomeType.TUNDRA,
                classifier.classify(climate(-5.0, 500.0), 80)
        );
    }

    @Test
    void identifiesTaiga() {
        assertEquals(
                BiomeType.TAIGA,
                classifier.classify(climate(5.0, 800.0), 80)
        );
    }

    @Test
    void identifiesGrasslandInColdClimate() {
        assertEquals(
                BiomeType.GRASSLAND,
                classifier.classify(climate(5.0, 400.0), 80)
        );
    }

    @Test
    void identifiesGrasslandInColdDryClimate() {
        assertEquals(
                BiomeType.GRASSLAND,
                classifier.classify(climate(5.0, 200.0), 80)
        );
    }

    @Test
    void identifiesTropicalRainforest() {
        assertEquals(
                BiomeType.TROPICAL_RAINFOREST,
                classifier.classify(climate(26.0, 1200.0), 80)
        );
    }

    @Test
    void identifiesSavanna() {
        assertEquals(
                BiomeType.SAVANNA,
                classifier.classify(climate(26.0, 700.0), 80)
        );
    }

    @Test
    void identifiesDesertInHotClimate() {
        assertEquals(
                BiomeType.DESERT,
                classifier.classify(climate(26.0, 300.0), 80)
        );
    }

    @Test
    void identifiesTemperateForest() {
        assertEquals(
                BiomeType.TEMPERATE_FOREST,
                classifier.classify(climate(16.0, 800.0), 80)
        );
    }

    @Test
    void identifiesGrasslandInTemperateClimate() {
        assertEquals(
                BiomeType.GRASSLAND,
                classifier.classify(climate(16.0, 400.0), 80)
        );
    }

    @Test
    void identifiesDesertInTemperateClimate() {
        assertEquals(
                BiomeType.DESERT,
                classifier.classify(climate(16.0, 200.0), 80)
        );
    }

    @Test
    void identifiesMountains() {
        assertEquals(
                BiomeType.MOUNTAINS,
                classifier.classify(climate(10.0, 800.0), 170)
        );
    }

    @Test
    void highMountainsBecomeSnowyEvenInWarmClimate() {
        assertEquals(
                BiomeType.SNOWY_MOUNTAINS,
                classifier.classify(climate(20.0, 800.0), 210)
        );
    }

    @Test
    void coldMountainsBecomeSnowy() {
        assertEquals(
                BiomeType.SNOWY_MOUNTAINS,
                classifier.classify(climate(-5.0, 800.0), 170)
        );
    }

    @Test
    void mountainsOverrideBiomeFamily() {
        assertEquals(
                BiomeType.MOUNTAINS,
                classifier.classify(
                        climate(10.0, 800.0),
                        170,
                        BiomeFamily.FOREST
                )
        );
    }

    private ClimateData climate(
            double temperature,
            double precipitation
    ) {
        return new ClimateData(
                temperature,
                precipitation,
                10000.0,
                0.5
        );
    }
}