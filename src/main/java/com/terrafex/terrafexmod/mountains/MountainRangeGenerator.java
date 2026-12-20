package com.terrafex.terrafexmod.mountains;

import com.terrafex.terrafexmod.config.WorldConfig;
import com.terrafex.terrafexmod.geography.GeographicRegion;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class MountainRangeGenerator {

    private static final long MOUNTAIN_SEED_SALT =
            0x6A09E667F3BCC909L;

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

        double coverage = config.mountainCoverage();

        if (coverage <= 0.0 || continents.isEmpty()) {
            return List.of();
        }

        Random random = new Random(
                config.seed() ^ MOUNTAIN_SEED_SALT
        );

        int rangesPerContinent = Math.max(
                1,
                (int) Math.ceil(coverage / 30.0)
        );

        List<GeographicRegion> ranges = new ArrayList<>();

        int nextId = 0;

        for (GeographicRegion continent : continents) {

            if (continent.type()
                    != GeographicRegion.RegionType.CONTINENT) {
                continue;
            }

            boolean xIsMajorAxis =
                    continent.radiusX() >= continent.radiusZ();

            double majorRadius = Math.max(
                    continent.radiusX(),
                    continent.radiusZ()
            );

            double minorRadius = Math.min(
                    continent.radiusX(),
                    continent.radiusZ()
            );

            double majorAxisAngle = xIsMajorAxis
                    ? continent.rotation()
                    : continent.rotation() + Math.PI / 2.0;

            for (int i = 0; i < rangesPerContinent; i++) {

                double orientationVariation =
                        (random.nextDouble() - 0.5) * 0.7;

                double rotation =
                        majorAxisAngle + orientationVariation;

                double rangeLength = majorRadius
                        * (0.48 + random.nextDouble() * 0.17);

                double rangeWidth = minorRadius
                        * (
                        0.025
                                + coverage / 100.0 * 0.075
                );

                double alongOffset =
                        (random.nextDouble() - 0.5)
                                * majorRadius * 0.25;

                double acrossOffset =
                        (random.nextDouble() - 0.5)
                                * minorRadius * 0.30;

                double continentCos =
                        Math.cos(continent.rotation());

                double continentSin =
                        Math.sin(continent.rotation());

                double offsetX =
                        alongOffset * continentCos
                                - acrossOffset * continentSin;

                double offsetZ =
                        alongOffset * continentSin
                                + acrossOffset * continentCos;

                double centerX =
                        continent.centerX() + offsetX;

                double centerZ =
                        continent.centerZ() + offsetZ;

                ranges.add(new GeographicRegion(
                        nextId++,
                        GeographicRegion.RegionType.MOUNTAIN_RANGE,
                        centerX,
                        centerZ,
                        rangeLength,
                        rangeWidth,
                        rotation
                ));
            }
        }

        return List.copyOf(ranges);
    }
}
