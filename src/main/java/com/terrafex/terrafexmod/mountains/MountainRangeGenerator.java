package com.terrafex.terrafexmod.mountains;

import com.terrafex.terrafexmod.config.WorldConfig;
import com.terrafex.terrafexmod.geography.GeographicRegion;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class MountainRangeGenerator {

    private static final long MOUNTAIN_SEED_SALT =
            0x6A09E667F3BCC909L;

    private static final long CONTINENT_SEED_SALT =
            0x9E3779B97F4A7C15L;

    private static final int MAX_RANGES_PER_CONTINENT = 5;

    private static final double MIN_RANGE_LENGTH_FACTOR = 0.45;
    private static final double MAX_RANGE_LENGTH_FACTOR = 0.68;

    private static final double MIN_RANGE_WIDTH_FACTOR = 0.045;
    private static final double MAX_RANGE_WIDTH_FACTOR = 0.12;

    private static final double MIN_RANGE_WIDTH_BLOCKS = 300.0;

    private static final double MAX_MAJOR_OFFSET_FACTOR = 0.20;
    private static final double MAX_MINOR_OFFSET_FACTOR = 0.28;

    private static final double MAX_ORIENTATION_VARIATION = 0.50;

    private final WorldConfig config;

    public MountainRangeGenerator(WorldConfig config) {
        if (config == null) {
            throw new IllegalArgumentException(
                    "World configuration cannot be null."
            );
        }

        this.config = config;
    }

    public List<GeographicRegion> generate(
            List<GeographicRegion> continents
    ) {
        if (continents == null) {
            throw new IllegalArgumentException(
                    "Continents cannot be null."
            );
        }

        if (continents.stream().anyMatch(region -> region == null)) {
            throw new IllegalArgumentException(
                    "Continents cannot contain null regions."
            );
        }

        double coverage = config.mountainCoverage();

        if (coverage <= 0.0 || continents.isEmpty()) {
            return List.of();
        }

        double normalizedCoverage = clamp(
                coverage / 100.0,
                0.0,
                1.0
        );

        int rangeCount = calculateRangeCount(
                normalizedCoverage
        );

        List<GeographicRegion> ranges = new ArrayList<>();

        int nextId = 0;

        for (GeographicRegion continent : continents) {

            if (
                    continent.type()
                            != GeographicRegion.RegionType.CONTINENT
            ) {
                continue;
            }

            Random random = new Random(
                    mixSeed(
                            config.seed(),
                            continent.id()
                    )
            );

            List<GeographicRegion> continentRanges =
                    generateForContinent(
                            continent,
                            normalizedCoverage,
                            rangeCount,
                            random,
                            nextId
                    );

            ranges.addAll(continentRanges);
            nextId += continentRanges.size();
        }

        return List.copyOf(ranges);
    }

    private List<GeographicRegion> generateForContinent(
            GeographicRegion continent,
            double normalizedCoverage,
            int rangeCount,
            Random random,
            int firstRangeId
    ) {
        double majorRadius = Math.max(
                continent.radiusX(),
                continent.radiusZ()
        );

        double minorRadius = Math.min(
                continent.radiusX(),
                continent.radiusZ()
        );

        boolean xIsMajorAxis =
                continent.radiusX() >= continent.radiusZ();

        double majorAxisAngle = xIsMajorAxis
                ? continent.rotation()
                : continent.rotation() + Math.PI / 2.0;

        double widthFactor =
                MIN_RANGE_WIDTH_FACTOR
                        + normalizedCoverage
                        * (
                        MAX_RANGE_WIDTH_FACTOR
                                - MIN_RANGE_WIDTH_FACTOR
                );

        List<GeographicRegion> ranges =
                new ArrayList<>(rangeCount);

        for (int i = 0; i < rangeCount; i++) {

            double orientationVariation =
                    randomSigned(random)
                            * MAX_ORIENTATION_VARIATION;

            double rotation =
                    majorAxisAngle + orientationVariation;

            double lengthFactor = randomBetween(
                    random,
                    MIN_RANGE_LENGTH_FACTOR,
                    MAX_RANGE_LENGTH_FACTOR
            );

            double rangeLength =
                    majorRadius * lengthFactor;

            double widthVariation = randomBetween(
                    random,
                    0.85,
                    1.20
            );

            double rangeWidth = Math.max(
                    MIN_RANGE_WIDTH_BLOCKS,
                    minorRadius * widthFactor * widthVariation
            );

            double majorOffset =
                    randomSigned(random)
                            * majorRadius
                            * MAX_MAJOR_OFFSET_FACTOR;

            double minorOffset =
                    randomSigned(random)
                            * minorRadius
                            * MAX_MINOR_OFFSET_FACTOR;

            /*
             * Convert the major/minor offsets into the continent's
             * local X/Z axes before rotating them into world space.
             */
            double localOffsetX = xIsMajorAxis
                    ? majorOffset
                    : minorOffset;

            double localOffsetZ = xIsMajorAxis
                    ? minorOffset
                    : majorOffset;

            double continentCos =
                    Math.cos(continent.rotation());

            double continentSin =
                    Math.sin(continent.rotation());

            double offsetX =
                    localOffsetX * continentCos
                            - localOffsetZ * continentSin;

            double offsetZ =
                    localOffsetX * continentSin
                            + localOffsetZ * continentCos;

            double centerX =
                    continent.centerX() + offsetX;

            double centerZ =
                    continent.centerZ() + offsetZ;

            double[] fittedCenter = fitInsideContinent(
                    continent,
                    centerX,
                    centerZ,
                    rangeWidth
            );

            ranges.add(
                    new GeographicRegion(
                            firstRangeId + i,
                            GeographicRegion.RegionType.MOUNTAIN_RANGE,
                            fittedCenter[0],
                            fittedCenter[1],
                            rangeLength,
                            rangeWidth,
                            rotation
                    )
            );
        }

        return List.copyOf(ranges);
    }

    private static double[] fitInsideContinent(
            GeographicRegion continent,
            double centerX,
            double centerZ,
            double rangeWidth
    ) {
        double dx = centerX - continent.centerX();
        double dz = centerZ - continent.centerZ();

        double cos = Math.cos(continent.rotation());
        double sin = Math.sin(continent.rotation());

        double localX = dx * cos + dz * sin;
        double localZ = -dx * sin + dz * cos;

        double normalizedX =
                localX / continent.radiusX();

        double normalizedZ =
                localZ / continent.radiusZ();

        double maximumOffset = Math.max(
                0.0,
                0.62 - rangeWidth
                        / Math.min(
                        continent.radiusX(),
                        continent.radiusZ()
                )
        );

        double normalizedDistance = Math.sqrt(
                normalizedX * normalizedX
                        + normalizedZ * normalizedZ
        );

        if (
                normalizedDistance > maximumOffset
                        && normalizedDistance > 0.0
        ) {
            double scale =
                    maximumOffset / normalizedDistance;

            normalizedX *= scale;
            normalizedZ *= scale;
        }

        double fittedLocalX =
                normalizedX * continent.radiusX();

        double fittedLocalZ =
                normalizedZ * continent.radiusZ();

        double fittedX = continent.centerX()
                + fittedLocalX * cos
                - fittedLocalZ * sin;

        double fittedZ = continent.centerZ()
                + fittedLocalX * sin
                + fittedLocalZ * cos;

        return new double[]{
                fittedX,
                fittedZ
        };
    }

    private static int calculateRangeCount(
            double normalizedCoverage
    ) {
        if (normalizedCoverage <= 0.0) {
            return 0;
        }

        return Math.max(
                1,
                Math.min(
                        MAX_RANGES_PER_CONTINENT,
                        (int) Math.ceil(
                                normalizedCoverage * 6.0
                        )
                )
        );
    }

    private static double randomBetween(
            Random random,
            double minimum,
            double maximum
    ) {
        return minimum
                + random.nextDouble() * (maximum - minimum);
    }

    private static double randomSigned(Random random) {
        return random.nextDouble() * 2.0 - 1.0;
    }

    private static long mixSeed(
            long seed,
            int continentId
    ) {
        long value = seed
                ^ MOUNTAIN_SEED_SALT
                ^ ((long) continentId * CONTINENT_SEED_SALT);

        value = (value ^ (value >>> 30))
                * 0xBF58476D1CE4E5B9L;

        value = (value ^ (value >>> 27))
                * 0x94D049BB133111EBL;

        return value ^ (value >>> 31);
    }

    private static double clamp(
            double value,
            double minimum,
            double maximum
    ) {
        return Math.max(
                minimum,
                Math.min(maximum, value)
        );
    }
}
