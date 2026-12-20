
package com.terrafex.terrafexmod.continents;

import com.terrafex.terrafexmod.config.ContinentalDistribution;
import com.terrafex.terrafexmod.config.WorldConfig;
import com.terrafex.terrafexmod.geography.GeographicRegion;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class ContinentalGenerator {

    private static final double MIN_RADIUS_X = 0.12;
    private static final double MAX_RADIUS_X = 0.18;

    private static final double MIN_RADIUS_Z = 0.10;
    private static final double MAX_RADIUS_Z = 0.16;

    private final WorldConfig config;

    public ContinentalGenerator(WorldConfig config) {
        if (config == null) {
            throw new IllegalArgumentException(
                    "World configuration cannot be null."
            );
        }

        this.config = config;
    }

    public List<GeographicRegion> generate() {

        Random random = new Random(config.seed());

        int count = config.continentCount();

        double worldRadius =
                config.boundaryConfig().terrainRadius();

        List<ContinentShape> shapes =
                generateShapes(count, worldRadius, random);

        List<Position> positions = switch (
                config.continentalDistribution()
                ) {
            case EVEN -> generateEvenPositions(
                    shapes,
                    worldRadius,
                    random
            );

            case CLUSTERED -> generateClusteredPositions(
                    shapes,
                    worldRadius,
                    random
            );

            case HYBRID -> generateHybridPositions(
                    shapes,
                    worldRadius,
                    random
            );
        };

        List<GeographicRegion> continents =
                new ArrayList<>(count);

        for (int i = 0; i < count; i++) {

            ContinentShape shape = shapes.get(i);
            Position position = positions.get(i);

            continents.add(new GeographicRegion(
                    i,
                    GeographicRegion.RegionType.CONTINENT,
                    position.x(),
                    position.z(),
                    shape.radiusX(),
                    shape.radiusZ(),
                    shape.rotation()
            ));
        }

        return List.copyOf(continents);
    }

    private List<ContinentShape> generateShapes(
            int count,
            double worldRadius,
            Random random
    ) {
        List<ContinentShape> shapes =
                new ArrayList<>(count);

        for (int i = 0; i < count; i++) {

            double radiusX = Math.max(
                    0.5,
                    worldRadius * (
                            MIN_RADIUS_X
                                    + random.nextDouble()
                                    * (MAX_RADIUS_X - MIN_RADIUS_X)
                    )
            );

            double radiusZ = Math.max(
                    0.5,
                    worldRadius * (
                            MIN_RADIUS_Z
                                    + random.nextDouble()
                                    * (MAX_RADIUS_Z - MIN_RADIUS_Z)
                    )
            );

            double rotation =
                    random.nextDouble() * Math.PI;

            shapes.add(new ContinentShape(
                    radiusX,
                    radiusZ,
                    rotation
            ));
        }

        return List.copyOf(shapes);
    }

    private List<Position> generateEvenPositions(
            List<ContinentShape> shapes,
            double worldRadius,
            Random random
    ) {
        int count = shapes.size();

        List<Position> positions =
                new ArrayList<>(count);

        // A single continent belongs exactly at the world origin.
        if (count == 1) {
            return List.of(new Position(0.0, 0.0));
        }

        double baseAngle =
                random.nextDouble() * Math.PI * 2.0;

        double angleStep =
                Math.PI * 2.0 / count;

        for (int i = 0; i < count; i++) {

            double angle = baseAngle
                    + angleStep * i
                    + (random.nextDouble() - 0.5)
                    * angleStep * 0.18;

            double distance =
                    worldRadius * (0.31 + random.nextDouble() * 0.07);

            double x = Math.cos(angle) * distance;
            double z = Math.sin(angle) * distance;

            positions.add(fitInsideBoundary(
                    x,
                    z,
                    shapes.get(i),
                    worldRadius
            ));
        }

        return List.copyOf(positions);
    }

    private List<Position> generateClusteredPositions(
            List<ContinentShape> shapes,
            double worldRadius,
            Random random
    ) {
        int count = shapes.size();

        int clusterCount = Math.min(
                3,
                Math.max(1, (count + 2) / 3)
        );

        double[] clusterX = new double[clusterCount];
        double[] clusterZ = new double[clusterCount];

        double baseAngle =
                random.nextDouble() * Math.PI * 2.0;

        for (int i = 0; i < clusterCount; i++) {

            double angle = baseAngle
                    + Math.PI * 2.0 * i / clusterCount;

            double distance = clusterCount == 1
                    ? 0.0
                    : worldRadius * 0.34;

            clusterX[i] = Math.cos(angle) * distance;
            clusterZ[i] = Math.sin(angle) * distance;
        }

        List<Position> positions =
                new ArrayList<>(count);

        for (int i = 0; i < count; i++) {

            int cluster = i % clusterCount;

            double offsetAngle =
                    random.nextDouble() * Math.PI * 2.0;

            double offsetDistance =
                    random.nextDouble() * worldRadius * 0.12;

            double x = clusterX[cluster]
                    + Math.cos(offsetAngle) * offsetDistance;

            double z = clusterZ[cluster]
                    + Math.sin(offsetAngle) * offsetDistance;

            positions.add(fitInsideBoundary(
                    x,
                    z,
                    shapes.get(i),
                    worldRadius
            ));
        }

        return List.copyOf(positions);
    }

    private List<Position> generateHybridPositions(
            List<ContinentShape> shapes,
            double worldRadius,
            Random random
    ) {
        int count = shapes.size();

        int independentCount = (count + 1) / 2;
        int clusteredCount = count - independentCount;

        List<Position> positions =
                new ArrayList<>(count);

        List<ContinentShape> independentShapes =
                shapes.subList(0, independentCount);

        positions.addAll(generateEvenPositions(
                independentShapes,
                worldRadius,
                random
        ));

        if (clusteredCount == 0) {
            return List.copyOf(positions);
        }

        double clusterAngle =
                random.nextDouble() * Math.PI * 2.0;

        double clusterDistance = worldRadius * 0.30;

        double clusterCenterX =
                Math.cos(clusterAngle) * clusterDistance;

        double clusterCenterZ =
                Math.sin(clusterAngle) * clusterDistance;

        for (int i = independentCount; i < count; i++) {

            double offsetAngle =
                    random.nextDouble() * Math.PI * 2.0;

            double offsetDistance =
                    random.nextDouble() * worldRadius * 0.10;

            double x = clusterCenterX
                    + Math.cos(offsetAngle) * offsetDistance;

            double z = clusterCenterZ
                    + Math.sin(offsetAngle) * offsetDistance;

            positions.add(fitInsideBoundary(
                    x,
                    z,
                    shapes.get(i),
                    worldRadius
            ));
        }

        return List.copyOf(positions);
    }

    private Position fitInsideBoundary(
            double x,
            double z,
            ContinentShape shape,
            double worldRadius
    ) {
        double cos = Math.cos(shape.rotation());
        double sin = Math.sin(shape.rotation());

        // Calculate the rotated ellipse's bounding extents.
        double extentX = Math.hypot(
                shape.radiusX() * cos,
                shape.radiusZ() * sin
        );

        double extentZ = Math.hypot(
                shape.radiusX() * sin,
                shape.radiusZ() * cos
        );

        double maximumX = Math.max(
                0.0,
                worldRadius - extentX
        );

        double maximumZ = Math.max(
                0.0,
                worldRadius - extentZ
        );

        double fittedX = Math.max(
                -maximumX,
                Math.min(maximumX, x)
        );

        double fittedZ = Math.max(
                -maximumZ,
                Math.min(maximumZ, z)
        );

        return new Position(fittedX, fittedZ);
    }

    private record ContinentShape(
            double radiusX,
            double radiusZ,
            double rotation
    ) {
    }

    private record Position(
            double x,
            double z
    ) {
    }
}
