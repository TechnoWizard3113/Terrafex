
package com.terrafex.terrafexmod.continents;

import com.terrafex.terrafexmod.config.WorldConfig;
import com.terrafex.terrafexmod.geography.GeographicRegion;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ContinentalGenerator {

    private final WorldConfig config;

    public ContinentalGenerator(WorldConfig config) {
        this.config = config;
    }

    public List<GeographicRegion> generate() {
        Random random = new Random(config.seed());

        List<GeographicRegion> continents = new ArrayList<>();

        int count = config.continentCount();

        double worldRadius = 30000.0;

        for (int i = 0; i < count; i++) {

            double angle = random.nextDouble() * Math.PI * 2;

            double distance = random.nextDouble() * worldRadius;

            double centerX = Math.cos(angle) * distance;
            double centerZ = Math.sin(angle) * distance;

            double radiusX = 5000 + random.nextDouble() * 5000;
            double radiusZ = 4000 + random.nextDouble() * 4000;

            double rotation = random.nextDouble() * Math.PI;

            GeographicRegion continent = new GeographicRegion(
                    i,
                    GeographicRegion.RegionType.CONTINENT,
                    centerX,
                    centerZ,
                    radiusX,
                    radiusZ,
                    rotation
            );

            continents.add(continent);
        }

        return List.copyOf(continents);
    }
}
