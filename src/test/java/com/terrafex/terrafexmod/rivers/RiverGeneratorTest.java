package com.terrafex.terrafexmod.rivers;

import com.terrafex.terrafexmod.climate.ClimateGenerator;
import com.terrafex.terrafexmod.config.ContinentalDistribution;
import com.terrafex.terrafexmod.config.WorldBoundaryConfig;
import com.terrafex.terrafexmod.config.WorldConfig;
import com.terrafex.terrafexmod.terrain.TerrainHeightSampler;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RiverGeneratorTest {

    private static final int TEST_GRID_SPACING = 2048;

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

    private ClimateGenerator createClimateGenerator(
            WorldConfig config
    ) {
        return new ClimateGenerator(
                config,
                List.of(),
                0,
                0
        );
    }

    private TerrainHeightSampler createDrainageTerrain(
            WorldConfig config
    ) {
        double radius = config.boundaryConfig().radiusBlocks();

        return (x, z) -> {

            boolean oceanOutlet =
                    Math.abs(x) <= TEST_GRID_SPACING / 2.0
                            && z <= -radius + TEST_GRID_SPACING / 2.0;

            if (oceanOutlet) {
                return OptionalInt.of(63);
            }

            int height = 80 + (int) Math.round(
                    Math.abs((double) x) / 1000.0
                            + Math.max(0.0, z + radius) / 1000.0
            );

            return OptionalInt.of(height);
        };
    }

    @Test
    void samplesTerrain() {
        WorldConfig config = createConfig();

        RiverGenerator generator = new RiverGenerator(
                config,
                createDrainageTerrain(config),
                createClimateGenerator(config),
                0,
                0,
                TEST_GRID_SPACING
        );

        assertTrue(generator.sampledPointCount() > 0);
    }

    @Test
    void identifiesRiverSegments() {
        WorldConfig config = createConfig();

        RiverGenerator generator = new RiverGenerator(
                config,
                createDrainageTerrain(config),
                createClimateGenerator(config),
                0,
                0,
                TEST_GRID_SPACING
        );

        assertTrue(generator.riverSegmentCount() > 0);
    }

    @Test
    void findsRiverProfiles() {
        WorldConfig config = createConfig();

        RiverGenerator generator = new RiverGenerator(
                config,
                createDrainageTerrain(config),
                createClimateGenerator(config),
                0,
                0,
                TEST_GRID_SPACING
        );

        boolean foundRiver = false;

        double radius = config.boundaryConfig().radiusBlocks();

        int dimension = (int) Math.ceil(
                (2.0 * radius) / TEST_GRID_SPACING
        ) + 1;

        for (int row = 0; row < dimension && !foundRiver; row++) {
            for (int column = 0; column < dimension; column++) {

                int x = (int) Math.round(
                        -radius + (double) column * TEST_GRID_SPACING
                );

                int z = (int) Math.round(
                        -radius + (double) row * TEST_GRID_SPACING
                );

                if (generator.riverDepthAt(x, z) > 0.0) {
                    foundRiver = true;

                    RiverProfile profile =
                            generator.riverAt(x, z).orElseThrow();

                    assertNotNull(profile);
                    assertTrue(profile.widthBlocks() > 0.0);
                    assertTrue(profile.depthBlocks() > 0.0);
                    assertTrue(profile.flowAccumulation() > 0.0);

                    break;
                }
            }
        }

        assertTrue(foundRiver);
    }

    @Test
    void oceanOnlyTerrainHasNoRiverSegments() {
        WorldConfig config = createConfig();

        TerrainHeightSampler oceanTerrain =
                (x, z) -> OptionalInt.of(63);

        RiverGenerator generator = new RiverGenerator(
                config,
                oceanTerrain,
                createClimateGenerator(config),
                0,
                0,
                TEST_GRID_SPACING
        );

        assertEquals(0, generator.riverSegmentCount());
        assertEquals(0.0, generator.riverDepthAt(0, 0));
    }

    @Test
    void producesDeterministicNetwork() {
        WorldConfig config = createConfig();

        RiverGenerator first = new RiverGenerator(
                config,
                createDrainageTerrain(config),
                createClimateGenerator(config),
                0,
                0,
                TEST_GRID_SPACING
        );

        RiverGenerator second = new RiverGenerator(
                config,
                createDrainageTerrain(config),
                createClimateGenerator(config),
                0,
                0,
                TEST_GRID_SPACING
        );

        assertEquals(
                first.riverSegmentCount(),
                second.riverSegmentCount()
        );

        assertEquals(
                first.riverDepthAt(0, 0),
                second.riverDepthAt(0, 0)
        );
    }
}
