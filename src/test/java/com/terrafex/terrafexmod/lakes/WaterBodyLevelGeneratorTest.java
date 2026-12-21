package com.terrafex.terrafexmod.lakes;

import com.terrafex.terrafexmod.geography.GeographicRegion;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WaterBodyLevelGeneratorTest {

    private WaterBody createLake() {
        GeographicRegion region = new GeographicRegion(
                100,
                GeographicRegion.RegionType.LAKE,
                0.0,
                0.0,
                1000.0,
                800.0,
                0.0
        );

        return new WaterBody(region, WaterBodyType.LAKE);
    }

    @Test
    void calculatesLevelBelowLowestRimHeight() {
        WaterBodyLevelGenerator generator =
                new WaterBodyLevelGenerator(
                        (x, z) -> OptionalInt.of(100)
                );

        WaterBodyLevel level =
                generator.calculateLevel(createLake()).orElseThrow();

        assertEquals(98, level.surfaceHeight());
    }

    @Test
    void usesLowestSampledRimHeight() {
        WaterBodyLevelGenerator generator =
                new WaterBodyLevelGenerator(
                        (x, z) -> OptionalInt.of(
                                Math.abs(x) < 500 ? 120 : 90
                        )
                );

        WaterBodyLevel level =
                generator.calculateLevel(createLake()).orElseThrow();

        assertEquals(88, level.surfaceHeight());
    }

    @Test
    void rejectsWaterBodiesWithOceanOnTheirRim() {
        WaterBodyLevelGenerator generator =
                new WaterBodyLevelGenerator(
                        (x, z) -> OptionalInt.of(
                                Math.abs(x) < 500 ? 100 : 63
                        )
                );

        assertTrue(
                generator.calculateLevel(createLake()).isEmpty()
        );
    }

    @Test
    void rejectsWaterBodiesWithMissingRimSamples() {
        WaterBodyLevelGenerator generator =
                new WaterBodyLevelGenerator(
                        (x, z) -> OptionalInt.empty()
                );

        assertTrue(
                generator.calculateLevel(createLake()).isEmpty()
        );
    }

    @Test
    void generatesLevelsForValidWaterBodies() {
        WaterBodyLevelGenerator generator =
                new WaterBodyLevelGenerator(
                        (x, z) -> OptionalInt.of(110)
                );

        List<WaterBodyLevel> levels = generator.generate(
                List.of(createLake())
        );

        assertEquals(1, levels.size());
        assertEquals(108, levels.getFirst().surfaceHeight());
    }

    @Test
    void returnsImmutableResults() {
        WaterBodyLevelGenerator generator =
                new WaterBodyLevelGenerator(
                        (x, z) -> OptionalInt.of(100)
                );

        List<WaterBodyLevel> levels = generator.generate(
                List.of(createLake())
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> levels.add(null)
        );
    }

    @Test
    void rejectsNullInputs() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new WaterBodyLevelGenerator(null)
        );

        WaterBodyLevelGenerator generator =
                new WaterBodyLevelGenerator(
                        (x, z) -> OptionalInt.of(100)
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generate(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> generator.calculateLevel(null)
        );
    }
}
