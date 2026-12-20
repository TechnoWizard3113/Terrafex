package com.terrafex.terrafexmod.geography;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoastlineGeneratorTest {

    private final CoastlineGenerator generator =
            new CoastlineGenerator();

    private GeographicRegion createContinent(
            double radiusX,
            double radiusZ,
            double rotation
    ) {
        return new GeographicRegion(
                0,
                GeographicRegion.RegionType.CONTINENT,
                0.0,
                0.0,
                radiusX,
                radiusZ,
                rotation
        );
    }

    @Test
    void continentCenterIsLand() {
        double strength = generator.landStrengthAt(
                createContinent(4000, 4000, 0),
                0,
                0,
                123L
        );

        assertTrue(strength > 0.8);
    }

    @Test
    void distantCoordinatesAreOcean() {
        double strength = generator.landStrengthAt(
                createContinent(4000, 4000, 0),
                7000,
                0,
                123L
        );

        assertEquals(0.0, strength);
    }

    @Test
    void landStrengthIsBetweenZeroAndOne() {
        GeographicRegion continent =
                createContinent(4000, 3000, 0.5);

        for (int x = -6000; x <= 6000; x += 500) {
            for (int z = -6000; z <= 6000; z += 500) {

                double strength = generator.landStrengthAt(
                        continent,
                        x,
                        z,
                        123L
                );

                assertTrue(strength >= 0.0);
                assertTrue(strength <= 1.0);
            }
        }
    }

    @Test
    void sameSeedProducesSameCoastline() {
        GeographicRegion continent =
                createContinent(4000, 3000, 0.5);

        double first = generator.landStrengthAt(
                continent,
                3800,
                500,
                123L
        );

        double second = generator.landStrengthAt(
                continent,
                3800,
                500,
                123L
        );

        assertEquals(first, second);
    }

    @Test
    void differentSeedsCanProduceDifferentCoastlines() {
        GeographicRegion continent =
                createContinent(4000, 3000, 0.5);

        double first = generator.landStrengthAt(
                continent,
                3800,
                500,
                123L
        );

        double second = generator.landStrengthAt(
                continent,
                3800,
                500,
                456L
        );

        assertNotEquals(first, second);
    }

    @Test
    void rotatedContinentUsesItsRotation() {
        GeographicRegion horizontal =
                createContinent(4000, 2000, 0);

        GeographicRegion rotated =
                createContinent(4000, 2000, Math.PI / 2);

        double horizontalStrength =
                generator.landStrengthAt(
                        horizontal, 0, 3500, 123L
                );

        double rotatedStrength =
                generator.landStrengthAt(
                        rotated, 0, 3500, 123L
                );

        assertTrue(rotatedStrength > horizontalStrength);
    }

    @Test
    void nonContinentRegionsDoNotGenerateLand() {
        GeographicRegion island = new GeographicRegion(
                1,
                GeographicRegion.RegionType.ISLAND,
                0,
                0,
                1000,
                1000,
                0
        );

        assertEquals(
                0.0,
                generator.landStrengthAt(island, 0, 0, 123L)
        );
    }

    @Test
    void rejectsNullRegion() {
        assertThrows(
                IllegalArgumentException.class,
                () -> generator.landStrengthAt(
                        null, 0, 0, 123L
                )
        );
    }
}
