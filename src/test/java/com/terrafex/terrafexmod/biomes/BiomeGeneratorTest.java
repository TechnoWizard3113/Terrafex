package com.terrafex.terrafexmod.biomes;

import com.terrafex.terrafexmod.climate.ClimateData;
import com.terrafex.terrafexmod.config.ContinentalDistribution;
import com.terrafex.terrafexmod.config.WorldBoundaryConfig;
import com.terrafex.terrafexmod.config.WorldConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BiomeGeneratorTest {

    private final BiomeClassifier classifier = new BiomeClassifier();

    private WorldConfig createConfig(
            double forest,
            double desert,
            double grassland,
            double tundra
    ) {
        return new WorldConfig(
                123L,
                55.0,
                1,
                ContinentalDistribution.HYBRID,
                WorldBoundaryConfig.defaultConfig(),
                20.0,
                12.0,
                forest,
                desert,
                grassland,
                tundra
        );
    }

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
    void usesForestDistribution() {
        BiomeGenerator generator =
                new BiomeGenerator(
                        createConfig(100.0, 0.0, 0.0, 0.0)
                );

        assertEquals(
                BiomeType.TEMPERATE_FOREST,
                generator.biomeAt(
                        1000,
                        2000,
                        100,
                        climate(18.0, 800.0)
                )
        );
    }

    @Test
    void usesDesertDistribution() {
        BiomeGenerator generator =
                new BiomeGenerator(
                        createConfig(0.0, 100.0, 0.0, 0.0)
                );

        assertEquals(
                BiomeType.DESERT,
                generator.biomeAt(
                        1000,
                        2000,
                        100,
                        climate(25.0, 1200.0)
                )
        );
    }

    @Test
    void usesGrasslandDistribution() {
        BiomeGenerator generator =
                new BiomeGenerator(
                        createConfig(0.0, 0.0, 100.0, 0.0)
                );

        assertEquals(
                BiomeType.GRASSLAND,
                generator.biomeAt(
                        1000,
                        2000,
                        100,
                        climate(18.0, 800.0)
                )
        );
    }

    @Test
    void usesTundraDistribution() {
        BiomeGenerator generator =
                new BiomeGenerator(
                        createConfig(0.0, 0.0, 0.0, 100.0)
                );

        assertEquals(
                BiomeType.TUNDRA,
                generator.biomeAt(
                        1000,
                        2000,
                        100,
                        climate(-5.0, 400.0)
                )
        );
    }

    @Test
    void climateRefinesForestFamily() {
        BiomeGenerator generator =
                new BiomeGenerator(
                        createConfig(100.0, 0.0, 0.0, 0.0)
                );

        assertEquals(
                BiomeType.TROPICAL_RAINFOREST,
                generator.biomeAt(
                        1000,
                        2000,
                        100,
                        climate(28.0, 1400.0)
                )
        );
    }

    @Test
    void warmGrasslandBecomesSavanna() {
        BiomeGenerator generator =
                new BiomeGenerator(
                        createConfig(0.0, 0.0, 100.0, 0.0)
                );

        assertEquals(
                BiomeType.SAVANNA,
                generator.biomeAt(
                        1000,
                        2000,
                        100,
                        climate(28.0, 700.0)
                )
        );
    }

    @Test
    void oceanOverridesBiomeFamily() {
        BiomeGenerator generator =
                new BiomeGenerator(
                        createConfig(0.0, 100.0, 0.0, 0.0)
                );

        assertEquals(
                BiomeType.OCEAN,
                generator.biomeAt(
                        1000,
                        2000,
                        63,
                        climate(25.0, 1200.0)
                )
        );
    }

    @Test
    void mountainsOverrideBiomeFamily() {
        BiomeGenerator generator =
                new BiomeGenerator(
                        createConfig(0.0, 100.0, 0.0, 0.0)
                );

        assertEquals(
                BiomeType.MOUNTAINS,
                generator.biomeAt(
                        1000,
                        2000,
                        170,
                        climate(10.0, 800.0)
                )
        );
    }

    @Test
    void rejectsNullClimateData() {
        BiomeGenerator generator =
                new BiomeGenerator(
                        createConfig(35.0, 15.0, 40.0, 10.0)
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> generator.biomeAt(
                        1000,
                        2000,
                        100,
                        null
                )
        );
    }

    @Test
    void highMountainsBecomeSnowyEvenInWarmClimate() {
        assertEquals(
                BiomeType.SNOWY_MOUNTAINS,
                classifier.classify(
                        climate(20.0, 800.0),
                        210
                )
        );
    }
}
