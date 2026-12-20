package com.terrafex.terrafexmod.mountains;

import com.terrafex.terrafexmod.config.ContinentalDistribution;
import com.terrafex.terrafexmod.config.WorldBoundaryConfig;
import com.terrafex.terrafexmod.config.WorldConfig;
import com.terrafex.terrafexmod.geography.GeographicRegion;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MountainRangeGeneratorTest {

    private WorldConfig createConfig(
            long seed,
            double coverage
    ) {
        return new WorldConfig(
                seed,
                55.0,
                2,
                ContinentalDistribution.HYBRID,
                WorldBoundaryConfig.defaultConfig(),
                20.0,
                coverage,
                35.0,
                15.0,
                40.0,
                10.0
        );
    }

    private List<GeographicRegion> createContinents() {
        return List.of(
                new GeographicRegion(
                        0,
                        GeographicRegion.RegionType.CONTINENT,
                        -8000,
                        0,
                        7000,
                        5000,
                        0.3
                ),
                new GeographicRegion(
                        1,
                        GeographicRegion.RegionType.CONTINENT,
                        8000,
                        0,
                        6000,
                        4000,
                        0.8
                )
        );
    }

    @Test
    void generatesMountainRangesForContinents() {
        WorldConfig config = createConfig(123L, 12.0);

        List<GeographicRegion> ranges =
                new MountainRangeGenerator(config)
                        .generate(createContinents());

        assertEquals(2, ranges.size());
    }

    @Test
    void generatesOnlyMountainRangeRegions() {
        WorldConfig config = createConfig(123L, 12.0);

        List<GeographicRegion> ranges =
                new MountainRangeGenerator(config)
                        .generate(createContinents());

        assertTrue(ranges.stream().allMatch(
                region -> region.type()
                        == GeographicRegion.RegionType.MOUNTAIN_RANGE
        ));
    }

    @Test
    void zeroCoverageGeneratesNoMountainRanges() {
        WorldConfig config = createConfig(123L, 0.0);

        List<GeographicRegion> ranges =
                new MountainRangeGenerator(config)
                        .generate(createContinents());

        assertTrue(ranges.isEmpty());
    }

    @Test
    void generatesNoRangesWithoutContinents() {
        WorldConfig config = createConfig(123L, 12.0);

        List<GeographicRegion> ranges =
                new MountainRangeGenerator(config)
                        .generate(List.of());

        assertTrue(ranges.isEmpty());
    }

    @Test
    void doesNotGenerateRangesForNonContinentalRegions() {
        WorldConfig config = createConfig(123L, 12.0);

        GeographicRegion island = new GeographicRegion(
                0,
                GeographicRegion.RegionType.ISLAND,
                0,
                0,
                1000,
                1000,
                0
        );

        List<GeographicRegion> ranges =
                new MountainRangeGenerator(config)
                        .generate(List.of(island));

        assertTrue(ranges.isEmpty());
    }

    @Test
    void sameSeedProducesSameMountainRanges() {
        WorldConfig config = createConfig(123L, 35.0);

        MountainRangeGenerator generator =
                new MountainRangeGenerator(config);

        List<GeographicRegion> first =
                generator.generate(createContinents());

        List<GeographicRegion> second =
                generator.generate(createContinents());

        assertEquals(first, second);
    }

    @Test
    void differentSeedsCanProduceDifferentRanges() {
        List<GeographicRegion> continents =
                createContinents();

        List<GeographicRegion> first =
                new MountainRangeGenerator(
                        createConfig(123L, 35.0)
                ).generate(continents);

        List<GeographicRegion> second =
                new MountainRangeGenerator(
                        createConfig(456L, 35.0)
                ).generate(continents);

        assertNotEquals(first, second);
    }

    @Test
    void higherCoverageCreatesMoreRanges() {
        List<GeographicRegion> continents =
                createContinents();

        List<GeographicRegion> lowCoverage =
                new MountainRangeGenerator(
                        createConfig(123L, 12.0)
                ).generate(continents);

        List<GeographicRegion> highCoverage =
                new MountainRangeGenerator(
                        createConfig(123L, 65.0)
                ).generate(continents);

        assertTrue(highCoverage.size() > lowCoverage.size());
    }

    @Test
    void mountainRangesHavePositiveDimensions() {
        WorldConfig config = createConfig(123L, 35.0);

        List<GeographicRegion> ranges =
                new MountainRangeGenerator(config)
                        .generate(createContinents());

        for (GeographicRegion range : ranges) {
            assertTrue(range.radiusX() > 0);
            assertTrue(range.radiusZ() > 0);
        }
    }
}
