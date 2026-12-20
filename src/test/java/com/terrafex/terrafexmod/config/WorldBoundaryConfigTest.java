
package com.terrafex.terrafexmod.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WorldBoundaryConfigTest {

    @Test
    void defaultConfigUsesExpectedValues() {
        WorldBoundaryConfig config =
                WorldBoundaryConfig.defaultConfig();

        assertEquals(20000, config.radiusBlocks());
        assertEquals(2048, config.oceanWidthBlocks());
        assertEquals(WorldBoundaryMode.CONTAINED, config.mode());
    }

    @Test
    void calculatesTerrainRadiusCorrectly() {
        WorldBoundaryConfig config =
                WorldBoundaryConfig.defaultConfig();

        assertEquals(17952, config.terrainRadius());
    }

    @Test
    void calculatesWorldBorderDiameterCorrectly() {
        WorldBoundaryConfig config =
                WorldBoundaryConfig.defaultConfig();

        assertEquals(40000.0, config.worldBorderDiameter());
    }

    @Test
    void acceptsDifferentWorldSizes() {
        assertDoesNotThrow(() ->
                new WorldBoundaryConfig(
                        10000, 1024, WorldBoundaryMode.CONTAINED
                )
        );

        assertDoesNotThrow(() ->
                new WorldBoundaryConfig(
                        20000, 2048, WorldBoundaryMode.OPEN
                )
        );

        assertDoesNotThrow(() ->
                new WorldBoundaryConfig(
                        50000, 4096, WorldBoundaryMode.CONTAINED
                )
        );
    }

    @Test
    void rejectsZeroRadius() {
        assertThrows(IllegalArgumentException.class, () ->
                new WorldBoundaryConfig(
                        0, 1000, WorldBoundaryMode.CONTAINED
                )
        );
    }

    @Test
    void rejectsZeroOceanWidth() {
        assertThrows(IllegalArgumentException.class, () ->
                new WorldBoundaryConfig(
                        20000, 0, WorldBoundaryMode.CONTAINED
                )
        );
    }

    @Test
    void rejectsOceanWiderThanWorldRadius() {
        assertThrows(IllegalArgumentException.class, () ->
                new WorldBoundaryConfig(
                        10000, 10000, WorldBoundaryMode.CONTAINED
                )
        );
    }

    @Test
    void rejectsNullMode() {
        assertThrows(IllegalArgumentException.class, () ->
                new WorldBoundaryConfig(
                        20000, 2048, null
                )
        );
    }
}
