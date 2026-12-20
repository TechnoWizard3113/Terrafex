package com.terrafex.terrafexmod.terrain;

import org.junit.jupiter.api.Test;

import java.util.OptionalInt;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RiverAwareTerrainHeightGeneratorTest {

    @Test
    void carvesRiverDepthIntoTerrain() {
        TerrainHeightSampler baseTerrain =
                (x, z) -> OptionalInt.of(100);

        RiverAwareTerrainHeightGenerator generator =
                new RiverAwareTerrainHeightGenerator(
                        baseTerrain,
                        (x, z) -> 5.0
                );

        assertEquals(
                95,
                generator.surfaceHeightAt(100, 200).orElseThrow()
        );
    }

    @Test
    void preservesTerrainOutsideRivers() {
        TerrainHeightSampler baseTerrain =
                (x, z) -> OptionalInt.of(120);

        RiverAwareTerrainHeightGenerator generator =
                new RiverAwareTerrainHeightGenerator(
                        baseTerrain,
                        (x, z) -> 0.0
                );

        assertEquals(
                120,
                generator.surfaceHeightAt(100, 200).orElseThrow()
        );
    }

    @Test
    void keepsRiverBedAboveSeaLevel() {
        TerrainHeightSampler baseTerrain =
                (x, z) -> OptionalInt.of(65);

        RiverAwareTerrainHeightGenerator generator =
                new RiverAwareTerrainHeightGenerator(
                        baseTerrain,
                        (x, z) -> 10.0
                );

        assertEquals(
                64,
                generator.surfaceHeightAt(100, 200).orElseThrow()
        );
    }

    @Test
    void doesNotModifyOceanTerrain() {
        TerrainHeightSampler baseTerrain =
                (x, z) -> OptionalInt.of(63);

        AtomicBoolean riverSamplerCalled =
                new AtomicBoolean(false);

        RiverAwareTerrainHeightGenerator generator =
                new RiverAwareTerrainHeightGenerator(
                        baseTerrain,
                        (x, z) -> {
                            riverSamplerCalled.set(true);
                            return 5.0;
                        }
                );

        assertEquals(
                63,
                generator.surfaceHeightAt(100, 200).orElseThrow()
        );

        assertEquals(false, riverSamplerCalled.get());
    }

    @Test
    void preservesMissingTerrainSamples() {
        TerrainHeightSampler baseTerrain =
                (x, z) -> OptionalInt.empty();

        RiverAwareTerrainHeightGenerator generator =
                new RiverAwareTerrainHeightGenerator(
                        baseTerrain,
                        (x, z) -> 5.0
                );

        assertEquals(
                OptionalInt.empty(),
                generator.surfaceHeightAt(100, 200)
        );
    }

    @Test
    void rejectsInvalidRiverDepth() {
        TerrainHeightSampler baseTerrain =
                (x, z) -> OptionalInt.of(100);

        RiverAwareTerrainHeightGenerator generator =
                new RiverAwareTerrainHeightGenerator(
                        baseTerrain,
                        (x, z) -> Double.NaN
                );

        assertThrows(
                IllegalStateException.class,
                () -> generator.surfaceHeightAt(100, 200)
        );
    }

    @Test
    void rejectsNullBaseTerrain() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new RiverAwareTerrainHeightGenerator(
                        null,
                        (x, z) -> 0.0
                )
        );
    }

    @Test
    void rejectsNullRiverSampler() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new RiverAwareTerrainHeightGenerator(
                        (x, z) -> OptionalInt.of(100),
                        null
                )
        );
    }
}
