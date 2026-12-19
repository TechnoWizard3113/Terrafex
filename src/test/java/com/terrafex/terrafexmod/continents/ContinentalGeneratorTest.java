package com.terrafex.terrafexmod.continents;

import com.terrafex.terrafexmod.config.WorldConfig;
import com.terrafex.terrafexmod.geography.GeographicRegion;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ContinentalGeneratorTest {

    @Test
    void generatesConfiguredNumberOfContinents() {
        WorldConfig config = WorldConfig.defaultConfig(123L);

        ContinentalGenerator generator = new ContinentalGenerator(config);

        List<GeographicRegion> continents = generator.generate();

        assertEquals(config.continentCount(), continents.size());
    }

    @Test
    void generatesOnlyContinents() {
        WorldConfig config = WorldConfig.defaultConfig(123L);

        ContinentalGenerator generator = new ContinentalGenerator(config);

        List<GeographicRegion> continents = generator.generate();

        assertTrue(continents.stream().allMatch(
                region -> region.type()
                        == GeographicRegion.RegionType.CONTINENT
        ));
    }

    @Test
    void sameSeedProducesSameContinents() {
        WorldConfig config = WorldConfig.defaultConfig(123L);

        List<GeographicRegion> first =
                new ContinentalGenerator(config).generate();

        List<GeographicRegion> second =
                new ContinentalGenerator(config).generate();

        assertEquals(first, second);
    }

    @Test
    void differentSeedsProduceDifferentContinents() {
        WorldConfig firstConfig = WorldConfig.defaultConfig(123L);
        WorldConfig secondConfig = WorldConfig.defaultConfig(456L);

        List<GeographicRegion> first =
                new ContinentalGenerator(firstConfig).generate();

        List<GeographicRegion> second =
                new ContinentalGenerator(secondConfig).generate();

        assertNotEquals(first, second);
    }
}