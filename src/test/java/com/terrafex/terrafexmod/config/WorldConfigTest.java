package com.terrafex.terrafexmod.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WorldConfigTest {

    @Test
    void defaultConfigCreatesValidConfiguration() {
        WorldConfig config = WorldConfig.defaultConfig(123L);

        assertEquals(123L, config.seed());
        assertEquals(5, config.continentCount());
    }

    @Test
    void rejectsOceanCoverageAbove100() {
        assertThrows(IllegalArgumentException.class, () ->
                new WorldConfig(
                        1L, 101.0, 5, 20.0, 12.0,
                        35.0, 15.0, 40.0, 10.0
                )
        );
    }

    @Test
    void rejectsNaNPercentage() {
        assertThrows(IllegalArgumentException.class, () ->
                new WorldConfig(
                        1L, Double.NaN, 5, 20.0, 12.0,
                        35.0, 15.0, 40.0, 10.0
                )
        );
    }

    @Test
    void rejectsBiomePercentagesThatDoNotTotal100() {
        assertThrows(IllegalArgumentException.class, () ->
                new WorldConfig(
                        1L, 55.0, 5, 20.0, 12.0,
                        35.0, 15.0, 40.0, 9.0
                )
        );
    }

    @Test
    void rejectsZeroContinents() {
        assertThrows(IllegalArgumentException.class, () ->
                new WorldConfig(
                        1L, 55.0, 0, 20.0, 12.0,
                        35.0, 15.0, 40.0, 10.0
                )
        );
    }
}