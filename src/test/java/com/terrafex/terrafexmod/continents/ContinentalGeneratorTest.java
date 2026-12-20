
package com.terrafex.terrafexmod.continents;

import com.terrafex.terrafexmod.config.ContinentalDistribution;
import com.terrafex.terrafexmod.config.WorldBoundaryConfig;
import com.terrafex.terrafexmod.config.WorldConfig;
import com.terrafex.terrafexmod.geography.GeographicRegion;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ContinentalGeneratorTest {

    private WorldConfig createConfig(
            long seed,
            int continentCount,
            ContinentalDistribution distribution
    ) {
        return new WorldConfig(
                seed,
                55.0,
                continentCount,
                distribution,
                WorldBoundaryConfig.defaultConfig(),
                20.0,
                12.0,
                35.0,
                15.0,
                40.0,
                10.0
        );
    }

    @Test
    void generatesConfiguredNumberOfContinents() {
        WorldConfig config = createConfig(
                123L,
                5,
                ContinentalDistribution.HYBRID
        );

        List<GeographicRegion> continents =
                new ContinentalGenerator(config).generate();

        assertEquals(5, continents.size());
    }

    @Test
    void generatesOnlyContinents() {
        WorldConfig config = createConfig(
                123L,
                5,
                ContinentalDistribution.HYBRID
        );

        List<GeographicRegion> continents =
                new ContinentalGenerator(config).generate();

        assertTrue(continents.stream().allMatch(
                region -> region.type()
                        == GeographicRegion.RegionType.CONTINENT
        ));
    }

    @Test
    void sameSeedProducesSameContinents() {
        WorldConfig config = createConfig(
                123L,
                5,
                ContinentalDistribution.HYBRID
        );

        List<GeographicRegion> first =
                new ContinentalGenerator(config).generate();

        List<GeographicRegion> second =
                new ContinentalGenerator(config).generate();

        assertEquals(first, second);
    }

    @Test
    void differentSeedsProduceDifferentContinents() {
        WorldConfig firstConfig = createConfig(
                123L,
                5,
                ContinentalDistribution.HYBRID
        );

        WorldConfig secondConfig = createConfig(
                456L,
                5,
                ContinentalDistribution.HYBRID
        );

        List<GeographicRegion> first =
                new ContinentalGenerator(firstConfig).generate();

        List<GeographicRegion> second =
                new ContinentalGenerator(secondConfig).generate();

        assertNotEquals(first, second);
    }

    @Test
    void allDistributionModesGenerateConfiguredCount() {
        for (ContinentalDistribution distribution
                : ContinentalDistribution.values()) {

            WorldConfig config = createConfig(
                    123L,
                    6,
                    distribution
            );

            List<GeographicRegion> continents =
                    new ContinentalGenerator(config).generate();

            assertEquals(
                    6,
                    continents.size(),
                    distribution + " generated the wrong number of continents."
            );
        }
    }

    @Test
    void distributionModesProduceDifferentLayouts() {
        List<GeographicRegion> even =
                new ContinentalGenerator(
                        createConfig(
                                123L,
                                6,
                                ContinentalDistribution.EVEN
                        )
                ).generate();

        List<GeographicRegion> clustered =
                new ContinentalGenerator(
                        createConfig(
                                123L,
                                6,
                                ContinentalDistribution.CLUSTERED
                        )
                ).generate();

        List<GeographicRegion> hybrid =
                new ContinentalGenerator(
                        createConfig(
                                123L,
                                6,
                                ContinentalDistribution.HYBRID
                        )
                ).generate();

        assertNotEquals(even, clustered);
        assertNotEquals(even, hybrid);
        assertNotEquals(clustered, hybrid);
    }

    @Test
    void continentsStayInsideTerrafexBoundary() {
        WorldConfig config = createConfig(
                123L,
                8,
                ContinentalDistribution.HYBRID
        );

        List<GeographicRegion> continents =
                new ContinentalGenerator(config).generate();

        double boundaryRadius =
                config.boundaryConfig().terrainRadius();

        for (GeographicRegion continent : continents) {

            double cos = Math.cos(continent.rotation());
            double sin = Math.sin(continent.rotation());

            double extentX = Math.hypot(
                    continent.radiusX() * cos,
                    continent.radiusZ() * sin
            );

            double extentZ = Math.hypot(
                    continent.radiusX() * sin,
                    continent.radiusZ() * cos
            );

            assertTrue(
                    Math.abs(continent.centerX()) + extentX
                            <= boundaryRadius + 0.000001
            );

            assertTrue(
                    Math.abs(continent.centerZ()) + extentZ
                            <= boundaryRadius + 0.000001
            );
        }
    }

    @Test
    void singleEvenContinentIsCenteredOnSpawn() {
        WorldConfig config = createConfig(
                123L,
                1,
                ContinentalDistribution.EVEN
        );

        GeographicRegion continent =
                new ContinentalGenerator(config)
                        .generate()
                        .getFirst();

        assertEquals(0.0, continent.centerX());
        assertEquals(0.0, continent.centerZ());
    }

    @Test
    void generatedContinentsHavePositiveDimensions() {
        WorldConfig config = createConfig(
                123L,
                5,
                ContinentalDistribution.HYBRID
        );

        List<GeographicRegion> continents =
                new ContinentalGenerator(config).generate();

        for (GeographicRegion continent : continents) {
            assertTrue(continent.radiusX() > 0);
            assertTrue(continent.radiusZ() > 0);
        }
    }
}
