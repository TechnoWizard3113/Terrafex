package com.terrafex.terrafexmod.worldgen;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TerrafexCaveGeneratorTest {

    private final TerrafexCaveGenerator generator =
            new TerrafexCaveGenerator(12345L);

    @Test
    void doesNotCarveNearSurface() {
        assertFalse(
                generator.shouldCarve(
                        20, 191, 20, 200, -64
                )
        );
    }

    @Test
    void doesNotCarveBeyondMaximumDepth() {
        assertFalse(
                generator.shouldCarve(
                        20, 19, 20, 200, -64
                )
        );
    }

    @Test
    void doesNotCarveNearWorldBottom() {
        assertFalse(
                generator.shouldCarve(
                        20, -56, 20, 200, -64
                )
        );
    }

    @Test
    void sameSeedProducesSameCaveField() {
        TerrafexCaveGenerator second =
                new TerrafexCaveGenerator(12345L);

        for (int x = 0; x < 128; x += 12) {
            for (int z = 0; z < 128; z += 12) {
                for (int y = 80; y < 180; y += 20) {
                    assertEquals(
                            generator.shouldCarve(
                                    x, y, z, 200, -64
                            ),
                            second.shouldCarve(
                                    x, y, z, 200, -64
                            )
                    );
                }
            }
        }
    }

    @Test
    void sampleRegionContainsBothCavesAndSolidStone() {
        boolean foundCave = false;
        boolean foundSolid = false;

        for (int x = 0; x < 256; x += 8) {
            for (int z = 0; z < 256; z += 8) {

                boolean carved = generator.shouldCarve(
                        x,
                        150,
                        z,
                        200,
                        -64
                );

                if (carved) {
                    foundCave = true;
                } else {
                    foundSolid = true;
                }
            }
        }

        assertTrue(foundCave, "Expected cave spaces in the sample region.");
        assertTrue(foundSolid, "Expected solid stone in the sample region.");
    }
}