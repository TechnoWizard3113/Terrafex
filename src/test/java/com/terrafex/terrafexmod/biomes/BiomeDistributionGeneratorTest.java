package com.terrafex.terrafexmod.biomes;

import com.terrafex.terrafexmod.config.ContinentalDistribution;
import com.terrafex.terrafexmod.config.WorldBoundaryConfig;
import com.terrafex.terrafexmod.config.WorldConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class BiomeDistributionGeneratorTest {

    private WorldConfig createConfig(
            long seed,
            double forest,
            double desert,
            double grassland,
            double tundra
    ) {
        return new WorldConfig(
                seed,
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

    @Test
    void assignsOnlyForestWhenForestCoverageIs100Percent() {
        BiomeDistributionGenerator generator =
                new BiomeDistributionGenerator(
                        createConfig(123L, 100.0, 0.0, 0.0, 0.0)
                );

        assertEquals(
                BiomeFamily.FOREST,
                generator.familyAt(15000, -23000)
        );
    }

    @Test
    void assignsOnlyDesertWhenDesertCoverageIs100Percent() {
        BiomeDistributionGenerator generator =
                new BiomeDistributionGenerator(
                        createConfig(123L, 0.0, 100.0, 0.0, 0.0)
                );

        assertEquals(
                BiomeFamily.DESERT,
                generator.familyAt(-12000, 8000)
        );
    }

    @Test
    void assignsOnlyGrasslandWhenGrasslandCoverageIs100Percent() {
        BiomeDistributionGenerator generator =
                new BiomeDistributionGenerator(
                        createConfig(123L, 0.0, 0.0, 100.0, 0.0)
                );

        assertEquals(
                BiomeFamily.GRASSLAND,
                generator.familyAt(4000, 9000)
        );
    }

    @Test
    void assignsOnlyTundraWhenTundraCoverageIs100Percent() {
        BiomeDistributionGenerator generator =
                new BiomeDistributionGenerator(
                        createConfig(123L, 0.0, 0.0, 0.0, 100.0)
                );

        assertEquals(
                BiomeFamily.TUNDRA,
                generator.familyAt(-5000, -7000)
        );
    }

    @Test
    void producesDeterministicResults() {
        WorldConfig config =
                createConfig(98765L, 35.0, 15.0, 40.0, 10.0);

        BiomeDistributionGenerator first =
                new BiomeDistributionGenerator(config);

        BiomeDistributionGenerator second =
                new BiomeDistributionGenerator(config);

        assertEquals(
                first.familyAt(12000, -8000),
                second.familyAt(12000, -8000)
        );
    }

    @Test
    void returnsAValidFamilyAcrossDifferentCoordinates() {
        BiomeDistributionGenerator generator =
                new BiomeDistributionGenerator(
                        createConfig(123L, 35.0, 15.0, 40.0, 10.0)
                );

        for (int x = -50000; x <= 50000; x += 5000) {
            for (int z = -50000; z <= 50000; z += 5000) {
                assertNotNull(generator.familyAt(x, z));
            }
        }
    }
}
