
package com.terrafex.terrafexmod.climate;

import com.terrafex.terrafexmod.config.WorldConfig;
import com.terrafex.terrafexmod.geography.CoastlineGenerator;
import com.terrafex.terrafexmod.geography.GeographicRegion;

import java.util.List;

public final class ClimateGenerator {

    private static final double BASE_TEMPERATURE_C = 28.0;
    private static final double LATITUDE_COOLING_C = 42.0;

    private static final double TEMPERATURE_LAPSE_RATE = 0.0065;

    private static final double BASE_PRECIPITATION_MM = 250.0;
    private static final double OCEAN_PRECIPITATION_MM = 1500.0;
    private static final double OCEAN_MOISTURE_DISTANCE = 7000.0;

    private final long seed;
    private final double worldRadius;

    private final List<GeographicRegion> continents;

    private final CoastlineGenerator coastlineGenerator;

    private final int spawnX;
    private final int spawnZ;

    public ClimateGenerator(
            WorldConfig config,
            List<GeographicRegion> continents,
            int spawnX,
            int spawnZ
    ) {
        if (config == null) {
            throw new IllegalArgumentException(
                    "World configuration cannot be null."
            );
        }

        if (continents == null) {
            throw new IllegalArgumentException(
                    "Continents cannot be null."
            );
        }

        this.seed = config.seed();

        this.worldRadius =
                config.boundaryConfig().radiusBlocks();

        if (!Double.isFinite(worldRadius) || worldRadius <= 0.0) {
            throw new IllegalArgumentException(
                    "World radius must be positive and finite."
            );
        }

        this.continents = List.copyOf(continents);

        this.spawnX = spawnX;
        this.spawnZ = spawnZ;

        this.coastlineGenerator = new CoastlineGenerator();
    }

    public ClimateData climateAt(
            int blockX,
            int blockZ,
            int surfaceHeight
    ) {
        double localX = (double) blockX - spawnX;
        double localZ = (double) blockZ - spawnZ;

        double latitude = calculateLatitude(localZ);

        double elevationAboveSeaLevel = Math.max(
                0.0,
                surfaceHeight - 63.0
        );

        double temperature = calculateTemperature(
                latitude,
                elevationAboveSeaLevel
        );

        double oceanDistance = calculateOceanDistance(
                localX,
                localZ,
                surfaceHeight
        );

        double precipitation = calculatePrecipitation(
                latitude,
                oceanDistance
        );

        return new ClimateData(
                temperature,
                precipitation,
                oceanDistance,
                latitude
        );
    }

    private double calculateLatitude(double localZ) {
        return clamp(
                Math.abs(localZ) / worldRadius,
                0.0,
                1.0
        );
    }

    private double calculateTemperature(
            double latitude,
            double elevationAboveSeaLevel
    ) {
        double latitudeCooling =
                latitude * LATITUDE_COOLING_C;

        double elevationCooling =
                elevationAboveSeaLevel * TEMPERATURE_LAPSE_RATE;

        return BASE_TEMPERATURE_C
                - latitudeCooling
                - elevationCooling;
    }

    private double calculateOceanDistance(
            double x,
            double z,
            int surfaceHeight
    ) {
        if (surfaceHeight <= 63) {
            return 0.0;
        }

        double nearestOceanDistance =
                Double.POSITIVE_INFINITY;

        for (GeographicRegion continent : continents) {

            if (continent.type()
                    != GeographicRegion.RegionType.CONTINENT) {
                continue;
            }

            double landStrength =
                    coastlineGenerator.landStrengthAt(
                            continent,
                            x,
                            z,
                            seed
                    );

            if (landStrength <= 0.0) {
                continue;
            }

            double normalizedDistance =
                    normalizedDistance(continent, x, z);

            double distanceToCoast =
                    (1.0 - normalizedDistance)
                            * Math.min(
                            continent.radiusX(),
                            continent.radiusZ()
                    );

            nearestOceanDistance = Math.min(
                    nearestOceanDistance,
                    Math.max(0.0, distanceToCoast)
            );
        }

        if (!Double.isFinite(nearestOceanDistance)) {
            return 0.0;
        }

        return nearestOceanDistance;
    }

    private double calculatePrecipitation(
            double latitude,
            double oceanDistance
    ) {
        double oceanMoisture =
                OCEAN_PRECIPITATION_MM
                        * Math.exp(
                        -oceanDistance / OCEAN_MOISTURE_DISTANCE
                );

        double latitudeModifier =
                1.0 - 0.35 * latitude;

        double precipitation =
                (
                        BASE_PRECIPITATION_MM
                                + oceanMoisture
                ) * latitudeModifier;

        return Math.max(0.0, precipitation);
    }

    private static double normalizedDistance(
            GeographicRegion region,
            double x,
            double z
    ) {
        double dx = x - region.centerX();
        double dz = z - region.centerZ();

        double cos = Math.cos(region.rotation());
        double sin = Math.sin(region.rotation());

        double rotatedX = dx * cos + dz * sin;
        double rotatedZ = -dx * sin + dz * cos;

        double normalizedX =
                rotatedX / region.radiusX();

        double normalizedZ =
                rotatedZ / region.radiusZ();

        return Math.sqrt(
                normalizedX * normalizedX
                        + normalizedZ * normalizedZ
        );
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
