
package com.terrafex.terrafexmod.climate;

public record ClimateData(
        double meanAnnualTemperatureCelsius,
        double annualPrecipitationMm,
        double distanceToOceanBlocks,
        double normalizedLatitude
) {

    public ClimateData {
        if (!Double.isFinite(meanAnnualTemperatureCelsius)) {
            throw new IllegalArgumentException(
                    "Temperature must be finite."
            );
        }

        if (!Double.isFinite(annualPrecipitationMm)
                || annualPrecipitationMm < 0.0) {
            throw new IllegalArgumentException(
                    "Precipitation must be finite and non-negative."
            );
        }

        if (!Double.isFinite(distanceToOceanBlocks)
                || distanceToOceanBlocks < 0.0) {
            throw new IllegalArgumentException(
                    "Ocean distance must be finite and non-negative."
            );
        }

        if (!Double.isFinite(normalizedLatitude)
                || normalizedLatitude < 0.0
                || normalizedLatitude > 1.0) {
            throw new IllegalArgumentException(
                    "Normalized latitude must be between 0 and 1."
            );
        }
    }
}
