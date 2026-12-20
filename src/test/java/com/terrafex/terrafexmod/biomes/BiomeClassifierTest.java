package com.terrafex.terrafexmod.biomes;

import com.terrafex.terrafexmod.climate.ClimateData;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BiomeClassifierTest {

    private final BiomeClassifier classifier =
            new BiomeClassifier();

    private ClimateData climate(
            double temperature,
            double precipitation
    ) {
        return new ClimateData(
                temperature,
                precipitation,
                1000.0,
                0.3
        );
    }

    @Test
    void identifiesOcean() {
        assertEquals(
                BiomeType.OCEAN,
                classifier.classify(
                        climate(25.0, 1500.0),
                        63
                )
        );
    }

    @Test
    void identifiesTropicalRainforest() {
        assertEquals(
                BiomeType.TROPICAL_RAINFOREST,
                classifier.classify(
                        climate(27.0, 1300.0),
                        100
                )
        );
    }

    @Test
    void identifiesSavanna() {
        assertEquals(
                BiomeType.SAVANNA,
                classifier.classify(
                        climate(28.0, 700.0),
                        100
                )
        );
    }

    @Test
    void identifiesDesert() {
        assertEquals(
                BiomeType.DESERT,
                classifier.classify(
                        climate(30.0, 200.0),
                        100
                )
        );
    }

    @Test
    void identifiesTemperateForest() {
        assertEquals(
                BiomeType.TEMPERATE_FOREST,
                classifier.classify(
                        climate(16.0, 900.0),
                        100
                )
        );
    }

    @Test
    void identifiesGrassland() {
        assertEquals(
                BiomeType.GRASSLAND,
                classifier.classify(
                        climate(18.0, 400.0),
                        100
                )
        );
    }

    @Test
    void identifiesTaiga() {
        assertEquals(
                BiomeType.TAIGA,
                classifier.classify(
                        climate(5.0, 800.0),
                        100
                )
        );
    }

    @Test
    void identifiesTundra() {
        assertEquals(
                BiomeType.TUNDRA,
                classifier.classify(
                        climate(-8.0, 400.0),
                        100
                )
        );
    }

    @Test
    void identifiesMountains() {
        assertEquals(
                BiomeType.MOUNTAINS,
                classifier.classify(
                        climate(10.0, 800.0),
                        200
                )
        );
    }

    @Test
    void identifiesSnowyMountains() {
        assertEquals(
                BiomeType.SNOWY_MOUNTAINS,
                classifier.classify(
                        climate(-5.0, 800.0),
                        200
                )
        );
    }

    @Test
    void rejectsNullClimateData() {
        assertThrows(
                IllegalArgumentException.class,
                () -> classifier.classify(null, 100)
        );
    }
}
