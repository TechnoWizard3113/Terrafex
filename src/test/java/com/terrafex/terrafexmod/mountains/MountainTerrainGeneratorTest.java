package com.terrafex.terrafexmod.mountains;

import com.terrafex.terrafexmod.geography.GeographicRegion;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MountainTerrainGeneratorTest {

    private final MountainTerrainGenerator generator =
            new MountainTerrainGenerator();

    private GeographicRegion createRange(
            int id,
            double centerX,
            double centerZ,
            double radiusX,
            double radiusZ,
            double rotation
    ) {
        return new GeographicRegion(
                id,
                GeographicRegion.RegionType.MOUNTAIN_RANGE,
                centerX,
                centerZ,
                radiusX,
                radiusZ,
                rotation
        );
    }

    @Test
    void generatesPositiveElevationInsideRange() {
        GeographicRegion range =
                createRange(0, 0, 0, 3000, 500, 0);

        double strength = generator.elevationStrengthAt(
                range,
                0,
                0,
                123L
        );

        assertTrue(strength > 0.0);
        assertTrue(strength <= 1.0);
    }

    @Test
    void generatesNoElevationOutsideRange() {
        GeographicRegion range =
                createRange(0, 0, 0, 3000, 500, 0);

        double strength = generator.elevationStrengthAt(
                range,
                4000,
                0,
                123L
        );

        assertEquals(0.0, strength);
    }

    @Test
    void generatesStrengthBetweenZeroAndOne() {
        GeographicRegion range =
                createRange(0, 0, 0, 3000, 500, 0.5);

        for (int x = -3500; x <= 3500; x += 250) {
            for (int z = -1000; z <= 1000; z += 100) {

                double strength =
                        generator.elevationStrengthAt(
                                range,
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
    void generatesConsistentResultsForSameSeed() {
        GeographicRegion range =
                createRange(0, 0, 0, 3000, 500, 0);

        double first = generator.elevationStrengthAt(
                range,
                500,
                100,
                123L
        );

        double second = generator.elevationStrengthAt(
                range,
                500,
                100,
                123L
        );

        assertEquals(first, second);
    }

    @Test
    void differentSeedsCanProduceDifferentTerrain() {
        GeographicRegion range =
                createRange(0, 0, 0, 3000, 500, 0);

        double first = generator.elevationStrengthAt(
                range,
                500,
                100,
                123L
        );

        double second = generator.elevationStrengthAt(
                range,
                500,
                100,
                456L
        );

        assertNotEquals(first, second);
    }

    @Test
    void rotatedRangeUsesItsOrientation() {
        GeographicRegion horizontal =
                createRange(0, 0, 0, 3000, 500, 0);

        GeographicRegion vertical =
                createRange(0, 0, 0, 3000, 500, Math.PI / 2);

        double horizontalStrength =
                generator.elevationStrengthAt(
                        horizontal,
                        0,
                        1000,
                        123L
                );

        double verticalStrength =
                generator.elevationStrengthAt(
                        vertical,
                        0,
                        1000,
                        123L
                );

        assertNotEquals(
                horizontalStrength,
                verticalStrength
        );
    }

    @Test
    void nonMountainRegionsGenerateNoElevation() {
        GeographicRegion continent = new GeographicRegion(
                0,
                GeographicRegion.RegionType.CONTINENT,
                0,
                0,
                3000,
                2000,
                0
        );

        assertEquals(
                0.0,
                generator.elevationStrengthAt(
                        continent,
                        0,
                        0,
                        123L
                )
        );
    }

    @Test
    void rejectsNullRange() {
        assertThrows(
                IllegalArgumentException.class,
                () -> generator.elevationStrengthAt(
                        null,
                        0,
                        0,
                        123L
                )
        );
    }
}
