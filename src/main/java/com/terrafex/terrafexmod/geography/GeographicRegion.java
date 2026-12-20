
package com.terrafex.terrafexmod.geography;

public record GeographicRegion(
        int id,
        RegionType type,

        double centerX,
        double centerZ,

        double radiusX,
        double radiusZ,

        double rotation
) {

    public GeographicRegion {
        if (id < 0) {
            throw new IllegalArgumentException(
                    "Region ID cannot be negative."
            );
        }

        if (type == null) {
            throw new IllegalArgumentException(
                    "Region type cannot be null."
            );
        }

        if (!Double.isFinite(centerX) || !Double.isFinite(centerZ)) {
            throw new IllegalArgumentException(
                    "Region coordinates must be finite."
            );
        }

        if (!Double.isFinite(radiusX) || !Double.isFinite(radiusZ)
                || radiusX <= 0 || radiusZ <= 0) {
            throw new IllegalArgumentException(
                    "Region radii must be positive and finite."
            );
        }

        if (!Double.isFinite(rotation)) {
            throw new IllegalArgumentException(
                    "Rotation must be finite."
            );
        }
    }

    public enum RegionType {
        CONTINENT,
        ISLAND,
        MOUNTAIN_RANGE,
        INLAND_SEA,
        DESERT_BASIN,
        PLATEAU,
        ARCHIPELAGO,
        LAKE
    }

    public boolean contains(double x, double z) {
        double dx = x - centerX;
        double dz = z - centerZ;

        double cos = Math.cos(rotation);
        double sin = Math.sin(rotation);

        double rotatedX = dx * cos + dz * sin;
        double rotatedZ = -dx * sin + dz * cos;

        double normalizedX = rotatedX / radiusX;
        double normalizedZ = rotatedZ / radiusZ;

        return normalizedX * normalizedX
                + normalizedZ * normalizedZ <= 1.0;
    }
}
