
package com.terrafex.terrafexmod.climate;

import com.terrafex.terrafexmod.config.ContinentalDistribution;
import com.terrafex.terrafexmod.config.WorldBoundaryConfig;
import com.terrafex.terrafexmod.config.WorldConfig;
import com.terrafex.terrafexmod.geography.GeographicRegion;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClimateGeneratorTest {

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

    private List<GeographicRegion> createContinents() {
        return List.of(
                new GeographicRegion(
                        0,
                        GeographicRegion.RegionType.CONTINENT,
                        0,
                        0,
                        12000,
                        12000,
                        0
                )
        );
    }

    private ClimateGenerator createGenerator() {
        return new ClimateGenerator(
                createConfig(),
                createContinents(),
                0,
                0
        );
    }

    @Test
    void calculatesWarmClimateNearEquator() {
        ClimateData climate =
                createGenerator().climateAt(0, 0, 63);

        assertEquals(
                28.0,
                climate.meanAnnualTemperatureCelsius(),
                0.0001
        );
    }

    @Test
    void temperatureDecreasesWithLatitude() {
        ClimateGenerator generator = createGenerator();

        ClimateData equator =
                generator.climateAt(0, 0, 63);

        ClimateData higherLatitude =
                generator.climateAt(0, 15000, 63);

        assertTrue(
                equator.meanAnnualTemperatureCelsius()
                        > higherLatitude.meanAnnualTemperatureCelsius()
        );
    }

    @Test
    void temperatureDecreasesWithElevation() {
        ClimateGenerator generator = createGenerator();

        ClimateData lowElevation =
                generator.climateAt(0, 0, 63);

        ClimateData highElevation =
                generator.climateAt(0, 0, 1500);

        assertTrue(
                lowElevation.meanAnnualTemperatureCelsius()
                        > highElevation.meanAnnualTemperatureCelsius()
        );
    }

    @Test
    void precipitationDecreasesFartherFromOcean() {
        ClimateGenerator generator = createGenerator();

        ClimateData coastal =
                generator.climateAt(9000, 0, 100);

        ClimateData inland =
                generator.climateAt(0, 0, 100);

        assertTrue(
                coastal.annualPrecipitationMm()
                        > inland.annualPrecipitationMm()
        );
    }

    @Test
    void oceanSurfaceHasZeroOceanDistance() {
        ClimateData climate =
                createGenerator().climateAt(0, 0, 63);

        assertEquals(
                0.0,
                climate.distanceToOceanBlocks()
        );
    }

    @Test
    void latitudeRemainsWithinValidRange() {
        ClimateGenerator generator = createGenerator();

        ClimateData climate =
                generator.climateAt(0, 50000, 63);

        assertEquals(
                1.0,
                climate.normalizedLatitude()
        );
    }

    @Test
    void sameInputsProduceSameClimate() {
        ClimateGenerator generator = createGenerator();

        ClimateData first =
                generator.climateAt(3000, 4000, 150);

        ClimateData second =
                generator.climateAt(3000, 4000, 150);

        assertEquals(first, second);
    }

    @Test
    void worksWithoutContinents() {
        ClimateGenerator generator = new ClimateGenerator(
                createConfig(),
                List.of(),
                0,
                0
        );

        ClimateData climate =
                generator.climateAt(0, 0, 63);

        assertNotNull(climate);
        assertTrue(
                Double.isFinite(
                        climate.meanAnnualTemperatureCelsius()
                )
        );
    }

    @Test
    void rejectsInvalidClimateData() {
        assertThrows(IllegalArgumentException.class, () ->
                new ClimateData(
                        20.0,
                        -100.0,
                        500.0,
                        0.5
                )
        );

        assertThrows(IllegalArgumentException.class, () ->
                new ClimateData(
                        20.0,
                        1000.0,
                        500.0,
                        1.5
                )
        );
    }
}
