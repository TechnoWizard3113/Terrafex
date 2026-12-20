
package com.terrafex.terrafexmod.terrain;

import com.terrafex.terrafexmod.config.ContinentalDistribution;
import com.terrafex.terrafexmod.config.WorldBoundaryConfig;
import com.terrafex.terrafexmod.config.WorldBoundaryMode;
import com.terrafex.terrafexmod.config.WorldConfig;
import com.terrafex.terrafexmod.geography.GeographicRegion;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.*;

class TerrainHeightGeneratorTest {

    private WorldConfig createConfig(WorldBoundaryMode mode) {
        return new WorldConfig(
                123L,
                55.0,
                1,
                ContinentalDistribution.HYBRID,
                new WorldBoundaryConfig(10000, 1000, mode),
                20.0,
                12.0,
                35.0,
                15.0,
                40.0,
                10.0
        );
    }

    private GeographicRegion createContinent() {
        return new GeographicRegion(
                0,
                GeographicRegion.RegionType.CONTINENT,
                0,
                0,
                4000,
                4000,
                0
        );
    }

    @Test
    void generatesLandHeightInsideContinent() {
        TerrainHeightGenerator generator =
                new TerrainHeightGenerator(
                        createConfig(WorldBoundaryMode.OPEN),
                        List.of(createContinent()),
                        0,
                        0
                );

        OptionalInt height = generator.surfaceHeightAt(0, 0);

        assertTrue(height.isPresent());
        assertTrue(
                height.getAsInt()
                        > TerrainHeightGenerator.SEA_LEVEL
        );
    }

    @Test
    void generatesOceanOutsideContinents() {
        TerrainHeightGenerator generator =
                new TerrainHeightGenerator(
                        createConfig(WorldBoundaryMode.OPEN),
                        List.of(createContinent()),
                        0,
                        0
                );

        OptionalInt height = generator.surfaceHeightAt(7000, 0);

        assertEquals(
                TerrainHeightGenerator.SEA_LEVEL,
                height.orElseThrow()
        );
    }

    @Test
    void generatesBoundaryOceanAtSeaLevel() {
        TerrainHeightGenerator generator =
                new TerrainHeightGenerator(
                        createConfig(WorldBoundaryMode.OPEN),
                        List.of(createContinent()),
                        0,
                        0
                );

        OptionalInt height = generator.surfaceHeightAt(9500, 0);

        assertEquals(
                TerrainHeightGenerator.SEA_LEVEL,
                height.orElseThrow()
        );
    }

    @Test
    void leavesVanillaTerrainToMinecraft() {
        TerrainHeightGenerator generator =
                new TerrainHeightGenerator(
                        createConfig(WorldBoundaryMode.OPEN),
                        List.of(createContinent()),
                        0,
                        0
                );

        OptionalInt height = generator.surfaceHeightAt(10001, 0);

        assertTrue(height.isEmpty());
    }

    @Test
    void leavesContainedOutsideAreaUnassigned() {
        TerrainHeightGenerator generator =
                new TerrainHeightGenerator(
                        createConfig(WorldBoundaryMode.CONTAINED),
                        List.of(createContinent()),
                        0,
                        0
                );

        OptionalInt height = generator.surfaceHeightAt(10001, 0);

        assertTrue(height.isEmpty());
    }

    @Test
    void usesSpawnAsGeographicalOrigin() {
        TerrainHeightGenerator generator =
                new TerrainHeightGenerator(
                        createConfig(WorldBoundaryMode.OPEN),
                        List.of(createContinent()),
                        1000,
                        -2000
                );

        OptionalInt height = generator.surfaceHeightAt(
                1000,
                -2000
        );

        assertTrue(height.isPresent());
        assertTrue(
                height.getAsInt()
                        > TerrainHeightGenerator.SEA_LEVEL
        );
    }

    @Test
    void producesConsistentHeightsForSameSeed() {
        WorldConfig config = createConfig(WorldBoundaryMode.OPEN);

        TerrainHeightGenerator first =
                new TerrainHeightGenerator(
                        config,
                        List.of(createContinent()),
                        0,
                        0
                );

        TerrainHeightGenerator second =
                new TerrainHeightGenerator(
                        config,
                        List.of(createContinent()),
                        0,
                        0
                );

        assertEquals(
                first.surfaceHeightAt(1200, 800),
                second.surfaceHeightAt(1200, 800)
        );
    }

    @Test
    void generatesOnlySeaLevelWithoutContinents() {
        TerrainHeightGenerator generator =
                new TerrainHeightGenerator(
                        createConfig(WorldBoundaryMode.OPEN),
                        List.of(),
                        0,
                        0
                );

        OptionalInt height = generator.surfaceHeightAt(0, 0);

        assertEquals(
                TerrainHeightGenerator.SEA_LEVEL,
                height.orElseThrow()
        );
    }
}
