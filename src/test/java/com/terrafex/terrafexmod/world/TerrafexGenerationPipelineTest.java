package com.terrafex.terrafexmod.world;

import com.terrafex.terrafexmod.biomes.BiomeType;
import com.terrafex.terrafexmod.climate.ClimateData;
import com.terrafex.terrafexmod.config.ContinentalDistribution;
import com.terrafex.terrafexmod.config.WorldBoundaryConfig;
import com.terrafex.terrafexmod.config.WorldConfig;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TerrafexGenerationPipelineTest {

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

    @Test
    void assemblesAndRunsWithNoContinents() {
        TerrafexGenerationPipeline pipeline =
                new TerrafexGenerationPipeline(
                        createConfig(),
                        List.of(),
                        0,
                        0
                );

        assertTrue(pipeline.continents().isEmpty());
        assertTrue(pipeline.waterBodies().isEmpty());
        assertTrue(pipeline.waterBodyLevels().isEmpty());

        assertEquals(0, pipeline.riverSegmentCount());

        OptionalInt height = pipeline.surfaceHeightAt(0, 0);

        if (height.isPresent()) {
            Optional<ClimateData> climate =
                    pipeline.climateAt(0, 0);

            Optional<BiomeType> biome =
                    pipeline.biomeAt(0, 0);

            assertTrue(climate.isPresent());
            assertTrue(biome.isPresent());
        }

        assertTrue(
                pipeline.waterSurfaceHeightAt(0, 0).isEmpty()
        );

        assertTrue(pipeline.riverAt(0, 0).isEmpty());

        assertThrows(
                UnsupportedOperationException.class,
                () -> pipeline.continents().add(null)
        );
    }

    @Test
    void rejectsNullConfiguration() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TerrafexGenerationPipeline(
                        null,
                        List.of(),
                        0,
                        0
                )
        );
    }

    @Test
    void rejectsNullContinents() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TerrafexGenerationPipeline(
                        createConfig(),
                        null,
                        0,
                        0
                )
        );
    }
}
