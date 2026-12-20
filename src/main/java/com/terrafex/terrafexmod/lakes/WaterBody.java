package com.terrafex.terrafexmod.lakes;

import com.terrafex.terrafexmod.geography.GeographicRegion;

public record WaterBody(
        GeographicRegion region,
        WaterBodyType type
) {

    public WaterBody {
        if (region == null) {
            throw new IllegalArgumentException(
                    "Water body region cannot be null."
            );
        }

        if (type == null) {
            throw new IllegalArgumentException(
                    "Water body type cannot be null."
            );
        }

        GeographicRegion.RegionType expectedRegionType =
                switch (type) {
                    case LAKE -> GeographicRegion.RegionType.LAKE;
                    case INLAND_SEA ->
                            GeographicRegion.RegionType.INLAND_SEA;
                };

        if (region.type() != expectedRegionType) {
            throw new IllegalArgumentException(
                    "Water body type does not match its geographic region."
            );
        }
    }
}
