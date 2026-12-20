package com.terrafex.terrafexmod.boundary;

import com.terrafex.terrafexmod.config.WorldBoundaryConfig;
import com.terrafex.terrafexmod.config.WorldBoundaryMode;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WorldBoundaryCalculatorTest {

    @Test
    void classifiesInnerAreaAsTerrafex() {
        WorldBoundaryCalculator calculator =
                new WorldBoundaryCalculator(
                        new WorldBoundaryConfig(
                                10000, 1000,
                                WorldBoundaryMode.OPEN
                        ),
                        100, -200
                );

        assertEquals(
                WorldBoundaryZone.TERRAFEX,
                calculator.classify(5000, -200)
        );
    }

    @Test
    void classifiesOuterRingAsBoundaryOcean() {
        WorldBoundaryCalculator calculator =
                new WorldBoundaryCalculator(
                        new WorldBoundaryConfig(
                                10000, 1000,
                                WorldBoundaryMode.OPEN
                        ),
                        0, 0
                );

        assertEquals(
                WorldBoundaryZone.BOUNDARY_OCEAN,
                calculator.classify(9500, 0)
        );
    }

    @Test
    void classifiesOutsideAreaAsVanillaInOpenMode() {
        WorldBoundaryCalculator calculator =
                new WorldBoundaryCalculator(
                        new WorldBoundaryConfig(
                                10000, 1000,
                                WorldBoundaryMode.OPEN
                        ),
                        0, 0
                );

        assertEquals(
                WorldBoundaryZone.VANILLA,
                calculator.classify(10001, 0)
        );
    }

    @Test
    void classifiesOutsideAreaAsOutsideWorldInContainedMode() {
        WorldBoundaryCalculator calculator =
                new WorldBoundaryCalculator(
                        new WorldBoundaryConfig(
                                10000, 1000,
                                WorldBoundaryMode.CONTAINED
                        ),
                        0, 0
                );

        assertEquals(
                WorldBoundaryZone.OUTSIDE_WORLD,
                calculator.classify(10001, 0)
        );
    }

    @Test
    void measuresDistanceFromSpawn() {
        WorldBoundaryCalculator calculator =
                new WorldBoundaryCalculator(
                        WorldBoundaryConfig.defaultConfig(),
                        100, 200
                );

        assertEquals(
                5000,
                calculator.distanceFromSpawn(5100, 5200)
        );
    }

    @Test
    void boundaryWorksInAllFourDirections() {
        WorldBoundaryCalculator calculator =
                new WorldBoundaryCalculator(
                        new WorldBoundaryConfig(
                                10000, 1000,
                                WorldBoundaryMode.OPEN
                        ),
                        0, 0
                );

        assertEquals(
                WorldBoundaryZone.BOUNDARY_OCEAN,
                calculator.classify(9500, 0)
        );

        assertEquals(
                WorldBoundaryZone.BOUNDARY_OCEAN,
                calculator.classify(-9500, 0)
        );

        assertEquals(
                WorldBoundaryZone.BOUNDARY_OCEAN,
                calculator.classify(0, 9500)
        );

        assertEquals(
                WorldBoundaryZone.BOUNDARY_OCEAN,
                calculator.classify(0, -9500)
        );
    }

    @Test
    void squareCornerRemainsInsideBoundary() {
        WorldBoundaryCalculator calculator =
                new WorldBoundaryCalculator(
                        new WorldBoundaryConfig(
                                10000, 1000,
                                WorldBoundaryMode.OPEN
                        ),
                        0, 0
                );

        assertEquals(
                WorldBoundaryZone.BOUNDARY_OCEAN,
                calculator.classify(10000, 10000)
        );
    }
}