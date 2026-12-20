package com.terrafex.terrafexmod.lakes;

import com.terrafex.terrafexmod.config.ContinentalDistribution;
import com.terrafex.terrafexmod.config.WorldBoundaryConfig;
import com.terrafex.terrafexmod.config.WorldConfig;
import com.terrafex.terrafexmod.geography.GeographicRegion;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InlandWaterGeneratorTest {

    private WorldConfig createConfig() {
        return new WorldConfig(
                123L,
                55.0,
                1,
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

    private GeographicRegion createContinent(int id) {
        return new GeographicRegion(
                id,
                GeographicRegion.RegionType.CONTINENT,
                0.0,
                0.0,
                12000.0,
                10000.0,
                0.0
        );
    }

    @Test
    void generatesWaterBodiesForLargeContinents() {
        InlandWaterGenerator generator =
                new InlandWaterGenerator(
                        createConfig(),
                        List.of(createContinent(0))
                );

        List<WaterBody> waterBodies = generator.generate();

        assertFalse(waterBodies.isEmpty());
    }

    @Test
    void generatesLakesAndInlandSeas() {
        InlandWaterGenerator generator =
                new InlandWaterGenerator(
                        createConfig(),
                        List.of(createContinent(0))
                );

        List<WaterBody> waterBodies = generator.generate();

        assertTrue(
                waterBodies.stream().anyMatch(
                        body -> body.type() == WaterBodyType.LAKE
                )
        );

        assertTrue(
                waterBodies.stream().anyMatch(
                        body -> body.type() == WaterBodyType.INLAND_SEA
                )
        );
    }

    @Test
    void producesDeterministicResults() {
        List<GeographicRegion> continents =
                List.of(createContinent(0));

        InlandWaterGenerator first =
                new InlandWaterGenerator(
                        createConfig(),
                        continents
                );

        InlandWaterGenerator second =
                new InlandWaterGenerator(
                        createConfig(),
                        continents
                );

        assertEquals(first.generate(), second.generate());
    }

    @Test
    void ignoresNonContinentalRegions() {
        GeographicRegion island = new GeographicRegion(
                1,
                GeographicRegion.RegionType.ISLAND,
                0.0,
                0.0,
                8000.0,
                6000.0,
                0.0
        );

        InlandWaterGenerator generator =
                new InlandWaterGenerator(
                        createConfig(),
                        List.of(island)
                );

        assertTrue(generator.generate().isEmpty());
    }

    @Test
    void handlesEmptyContinents() {
        InlandWaterGenerator generator =
                new InlandWaterGenerator(
                        createConfig(),
                        List.of()
                );

        assertTrue(generator.generate().isEmpty());
    }

    @Test
    void returnsImmutableResults() {
        InlandWaterGenerator generator =
                new InlandWaterGenerator(
                        createConfig(),
                        List.of(createContinent(0))
                );

        List<WaterBody> waterBodies = generator.generate();

        assertThrows(
                UnsupportedOperationException.class,
                () -> waterBodies.add(null)
        );
    }

    @Test
    void rejectsMismatchedWaterBodyType() {
        GeographicRegion lakeRegion = new GeographicRegion(
                1,
                GeographicRegion.RegionType.LAKE,
                0.0,
                0.0,
                500.0,
                400.0,
                0.0
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new WaterBody(
                        lakeRegion,
                        WaterBodyType.INLAND_SEA
                )
        );
    }

    @Test
    void rejectsNullInputs() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new InlandWaterGenerator(
                        null,
                        List.of()
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new InlandWaterGenerator(
                        createConfig(),
                        null
                )
        );
    }
}
