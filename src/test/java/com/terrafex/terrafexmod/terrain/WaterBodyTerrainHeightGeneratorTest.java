package com.terrafex.terrafexmod.terrain;

import com.terrafex.terrafexmod.geography.GeographicRegion;
import com.terrafex.terrafexmod.lakes.WaterBody;
import com.terrafex.terrafexmod.lakes.WaterBodyLevel;
import com.terrafex.terrafexmod.lakes.WaterBodyType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WaterBodyTerrainHeightGeneratorTest {

    private WaterBodyLevel createLevel(WaterBodyType type) {
        GeographicRegion region = new GeographicRegion(
                100,
                type == WaterBodyType.LAKE
                        ? GeographicRegion.RegionType.LAKE
                        : GeographicRegion.RegionType.INLAND_SEA,
                0.0,
                0.0,
                1000.0,
                800.0,
                0.0
        );

        WaterBody body = new WaterBody(region, type);

        return new WaterBodyLevel(body, 98);
    }

    @Test
    void carvesLakeBasinAtCenter() {
        WaterBodyTerrainHeightGenerator generator =
                new WaterBodyTerrainHeightGenerator(
                        (x, z) -> OptionalInt.of(150),
                        List.of(createLevel(WaterBodyType.LAKE))
                );

        assertEquals(
                86,
                generator.surfaceHeightAt(0, 0).orElseThrow()
        );
    }

    @Test
    void createsShallowerBasinNearEdge() {
        WaterBodyTerrainHeightGenerator generator =
                new WaterBodyTerrainHeightGenerator(
                        (x, z) -> OptionalInt.of(150),
                        List.of(createLevel(WaterBodyType.LAKE))
                );

        int centerHeight = generator.surfaceHeightAt(
                0,
                0
        ).orElseThrow();

        int edgeHeight = generator.surfaceHeightAt(
                1000,
                0
        ).orElseThrow();

        assertTrue(edgeHeight > centerHeight);
        assertEquals(96, edgeHeight);
    }

    @Test
    void leavesTerrainOutsideWaterBodyUnchanged() {
        WaterBodyTerrainHeightGenerator generator =
                new WaterBodyTerrainHeightGenerator(
                        (x, z) -> OptionalInt.of(150),
                        List.of(createLevel(WaterBodyType.LAKE))
                );

        assertEquals(
                150,
                generator.surfaceHeightAt(1200, 0).orElseThrow()
        );
    }

    @Test
    void createsDeeperInlandSeaBasinThanLake() {
        WaterBodyTerrainHeightGenerator lakeGenerator =
                new WaterBodyTerrainHeightGenerator(
                        (x, z) -> OptionalInt.of(150),
                        List.of(createLevel(WaterBodyType.LAKE))
                );

        WaterBodyTerrainHeightGenerator seaGenerator =
                new WaterBodyTerrainHeightGenerator(
                        (x, z) -> OptionalInt.of(150),
                        List.of(createLevel(WaterBodyType.INLAND_SEA))
                );

        int lakeFloor = lakeGenerator.surfaceHeightAt(
                0,
                0
        ).orElseThrow();

        int seaFloor = seaGenerator.surfaceHeightAt(
                0,
                0
        ).orElseThrow();

        assertTrue(seaFloor < lakeFloor);
    }

    @Test
    void reportsWaterSurfaceHeightInsideBody() {
        WaterBodyTerrainHeightGenerator generator =
                new WaterBodyTerrainHeightGenerator(
                        (x, z) -> OptionalInt.of(150),
                        List.of(createLevel(WaterBodyType.LAKE))
                );

        assertEquals(
                98,
                generator.waterSurfaceHeightAt(0, 0).orElseThrow()
        );
    }

    @Test
    void reportsNoWaterSurfaceOutsideBody() {
        WaterBodyTerrainHeightGenerator generator =
                new WaterBodyTerrainHeightGenerator(
                        (x, z) -> OptionalInt.of(150),
                        List.of(createLevel(WaterBodyType.LAKE))
                );

        assertEquals(
                OptionalInt.empty(),
                generator.waterSurfaceHeightAt(1200, 0)
        );
    }

    @Test
    void preservesMissingTerrainSamples() {
        WaterBodyTerrainHeightGenerator generator =
                new WaterBodyTerrainHeightGenerator(
                        (x, z) -> OptionalInt.empty(),
                        List.of(createLevel(WaterBodyType.LAKE))
                );

        assertEquals(
                OptionalInt.empty(),
                generator.surfaceHeightAt(0, 0)
        );
    }

    @Test
    void rejectsNullInputs() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new WaterBodyTerrainHeightGenerator(
                        null,
                        List.of()
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new WaterBodyTerrainHeightGenerator(
                        (x, z) -> OptionalInt.of(100),
                        null
                )
        );
    }
}
