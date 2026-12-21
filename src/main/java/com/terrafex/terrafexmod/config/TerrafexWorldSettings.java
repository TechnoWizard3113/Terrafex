package com.terrafex.terrafexmod.config;

import java.util.ArrayList;
import java.util.List;

public record TerrafexWorldSettings(
        int oceanCoveragePercent,
        int continentCount,
        int islandFrequencyPercent,
        int mountainCoveragePercent,
        int generatedRegionRadiusBlocks,
        int oceanSeparationBlocks,
        int continentSizePercent,
        int mountainReliefPercent,
        int snowLineHeightBlocks,
        int coastlineRuggednessPercent,
        int riverDensityPercent,
        int lakeFrequencyPercent,
        ContinentalLayout continentalLayout,
        int forestPercent,
        int desertPercent,
        int grasslandPercent,
        int tundraPercent,
        List<ContinentSettings> continents
) {

    public enum ContinentalLayout {
        SCATTERED,
        NATURAL,
        CLUSTERED;

        public String displayName() {
            return switch (this) {
                case SCATTERED -> "Scattered";
                case NATURAL -> "Natural";
                case CLUSTERED -> "Clustered";
            };
        }
    }

    public enum BiomeCategory {
        FOREST,
        DESERT,
        GRASSLAND,
        TUNDRA
    }

    public record ContinentSettings(
            int index,
            int sizePercent,
            int mountainCoveragePercent,
            int forestPercent,
            int desertPercent,
            int grasslandPercent,
            int tundraPercent
    ) {

        public ContinentSettings {
            if (index < 0) {
                throw new IllegalArgumentException(
                        "Continent index cannot be negative."
                );
            }

            if (sizePercent < 25 || sizePercent > 200) {
                throw new IllegalArgumentException(
                        "Continent size must be between 25 and 200 percent."
                );
            }

            if (
                    mountainCoveragePercent < 0
                            || mountainCoveragePercent > 60
            ) {
                throw new IllegalArgumentException(
                        "Continent mountain coverage must be between 0 and 60 percent."
                );
            }

            validateBiomePercentages(
                    forestPercent,
                    desertPercent,
                    grasslandPercent,
                    tundraPercent
            );
        }

        public static ContinentSettings defaults(
                int index,
                int forest,
                int desert,
                int grassland,
                int tundra,
                int mountainCoverage
        ) {
            return new ContinentSettings(
                    index,
                    100,
                    mountainCoverage,
                    forest,
                    desert,
                    grassland,
                    tundra
            );
        }

        public ContinentSettings withSizePercent(int value) {
            return new ContinentSettings(
                    index,
                    value,
                    mountainCoveragePercent,
                    forestPercent,
                    desertPercent,
                    grasslandPercent,
                    tundraPercent
            );
        }

        public ContinentSettings withMountainCoveragePercent(int value) {
            return new ContinentSettings(
                    index,
                    sizePercent,
                    value,
                    forestPercent,
                    desertPercent,
                    grasslandPercent,
                    tundraPercent
            );
        }

        public ContinentSettings withBiomePercent(
                BiomeCategory category,
                int newPercent
        ) {
            int[] percentages = redistribute(
                    new int[]{
                            forestPercent,
                            desertPercent,
                            grasslandPercent,
                            tundraPercent
                    },
                    category.ordinal(),
                    newPercent
            );

            return new ContinentSettings(
                    index,
                    sizePercent,
                    mountainCoveragePercent,
                    percentages[0],
                    percentages[1],
                    percentages[2],
                    percentages[3]
            );
        }
    }

    public TerrafexWorldSettings {
        checkRange(
                oceanCoveragePercent,
                20,
                80,
                "Ocean coverage"
        );

        checkRange(
                continentCount,
                1,
                12,
                "Continent count"
        );

        checkRange(
                islandFrequencyPercent,
                0,
                50,
                "Island frequency"
        );

        checkRange(
                mountainCoveragePercent,
                0,
                60,
                "Mountain coverage"
        );

        checkRange(
                generatedRegionRadiusBlocks,
                10_000,
                100_000,
                "Generated region radius"
        );

        checkRange(
                oceanSeparationBlocks,
                1_000,
                30_000,
                "Ocean separation"
        );

        checkRange(
                continentSizePercent,
                40,
                200,
                "Continent size"
        );

        checkRange(
                mountainReliefPercent,
                50,
                200,
                "Mountain relief"
        );

        checkRange(
                snowLineHeightBlocks,
                100,
                240,
                "Mountain snow line"
        );

        checkRange(
                coastlineRuggednessPercent,
                0,
                100,
                "Coastline ruggedness"
        );

        checkRange(
                riverDensityPercent,
                0,
                200,
                "River density"
        );

        checkRange(
                lakeFrequencyPercent,
                0,
                200,
                "Lake frequency"
        );

        if (continentalLayout == null) {
            throw new IllegalArgumentException(
                    "Continental layout cannot be null."
            );
        }

        validateBiomePercentages(
                forestPercent,
                desertPercent,
                grasslandPercent,
                tundraPercent
        );

        if (continents == null) {
            throw new IllegalArgumentException(
                    "Continent settings cannot be null."
            );
        }

        if (continents.size() != continentCount) {
            throw new IllegalArgumentException(
                    "The number of continent profiles must match the continent count."
            );
        }

        continents = List.copyOf(continents);

        for (int i = 0; i < continents.size(); i++) {
            ContinentSettings continent = continents.get(i);

            if (continent == null || continent.index() != i) {
                throw new IllegalArgumentException(
                        "Continent profiles must be non-null and ordered by index."
                );
            }
        }
    }

    public static TerrafexWorldSettings defaults() {
        List<ContinentSettings> profiles = new ArrayList<>();

        for (int i = 0; i < 4; i++) {
            profiles.add(
                    ContinentSettings.defaults(
                            i,
                            35,
                            15,
                            40,
                            10,
                            15
                    )
            );
        }

        return new TerrafexWorldSettings(
                65,
                4,
                12,
                15,
                50_000,
                8_000,
                100,
                100,
                160,
                50,
                100,
                100,
                ContinentalLayout.NATURAL,
                35,
                15,
                40,
                10,
                profiles
        );
    }

    public static void validateBiomePercentages(
            int forest,
            int desert,
            int grassland,
            int tundra
    ) {
        checkRange(forest, 0, 100, "Forest coverage");
        checkRange(desert, 0, 100, "Desert coverage");
        checkRange(grassland, 0, 100, "Grassland coverage");
        checkRange(tundra, 0, 100, "Tundra coverage");

        int total = forest + desert + grassland + tundra;

        if (total != 100) {
            throw new IllegalArgumentException(
                    "Land biome percentages must total exactly 100 percent. Current total: "
                            + total
            );
        }
    }

    private static void checkRange(
            int value,
            int minimum,
            int maximum,
            String name
    ) {
        if (value < minimum || value > maximum) {
            throw new IllegalArgumentException(
                    name + " must be between "
                            + minimum + " and " + maximum + "."
            );
        }
    }

    private static int[] redistribute(
            int[] original,
            int selectedIndex,
            int selectedValue
    ) {
        checkRange(
                selectedValue,
                0,
                100,
                "Biome percentage"
        );

        int[] result = new int[4];

        result[selectedIndex] = selectedValue;

        int remaining = 100 - selectedValue;
        int oldRemainingTotal = 0;

        for (int i = 0; i < 4; i++) {
            if (i != selectedIndex) {
                oldRemainingTotal += original[i];
            }
        }

        if (oldRemainingTotal == 0) {
            int recipient = selectedIndex == 0 ? 1 : 0;
            result[recipient] = remaining;
            return result;
        }

        int assigned = 0;
        int[] remainders = new int[4];

        for (int i = 0; i < 4; i++) {
            if (i == selectedIndex) {
                continue;
            }

            int weighted = remaining * original[i];

            result[i] = weighted / oldRemainingTotal;
            remainders[i] = weighted % oldRemainingTotal;

            assigned += result[i];
        }

        int leftover = remaining - assigned;

        while (leftover > 0) {
            int bestIndex = -1;

            for (int i = 0; i < 4; i++) {
                if (i == selectedIndex || remainders[i] < 0) {
                    continue;
                }

                if (
                        bestIndex < 0
                                || remainders[i] > remainders[bestIndex]
                ) {
                    bestIndex = i;
                }
            }

            if (bestIndex < 0) {
                break;
            }

            result[bestIndex]++;
            remainders[bestIndex] = -1;
            leftover--;
        }

        return result;
    }

    public TerrafexWorldSettings withOceanCoveragePercent(int value) {
        return copy(
                value, continentCount, islandFrequencyPercent,
                mountainCoveragePercent, generatedRegionRadiusBlocks,
                oceanSeparationBlocks, continentSizePercent,
                mountainReliefPercent, snowLineHeightBlocks,
                coastlineRuggednessPercent, riverDensityPercent,
                lakeFrequencyPercent, continentalLayout,
                forestPercent, desertPercent, grasslandPercent,
                tundraPercent, continents
        );
    }

    public TerrafexWorldSettings withContinentCount(int value) {
        checkRange(value, 1, 12, "Continent count");

        List<ContinentSettings> updated = new ArrayList<>();

        for (int i = 0; i < value; i++) {
            if (i < continents.size()) {
                updated.add(continents.get(i));
            } else {
                updated.add(
                        ContinentSettings.defaults(
                                i,
                                forestPercent,
                                desertPercent,
                                grasslandPercent,
                                tundraPercent,
                                mountainCoveragePercent
                        )
                );
            }
        }

        return copy(
                oceanCoveragePercent, value, islandFrequencyPercent,
                mountainCoveragePercent, generatedRegionRadiusBlocks,
                oceanSeparationBlocks, continentSizePercent,
                mountainReliefPercent, snowLineHeightBlocks,
                coastlineRuggednessPercent, riverDensityPercent,
                lakeFrequencyPercent, continentalLayout,
                forestPercent, desertPercent, grasslandPercent,
                tundraPercent, updated
        );
    }

    public TerrafexWorldSettings withIslandFrequencyPercent(int value) {
        return copy(
                oceanCoveragePercent, continentCount, value,
                mountainCoveragePercent, generatedRegionRadiusBlocks,
                oceanSeparationBlocks, continentSizePercent,
                mountainReliefPercent, snowLineHeightBlocks,
                coastlineRuggednessPercent, riverDensityPercent,
                lakeFrequencyPercent, continentalLayout,
                forestPercent, desertPercent, grasslandPercent,
                tundraPercent, continents
        );
    }

    public TerrafexWorldSettings withMountainCoveragePercent(int value) {
        return copy(
                oceanCoveragePercent, continentCount, islandFrequencyPercent,
                value, generatedRegionRadiusBlocks,
                oceanSeparationBlocks, continentSizePercent,
                mountainReliefPercent, snowLineHeightBlocks,
                coastlineRuggednessPercent, riverDensityPercent,
                lakeFrequencyPercent, continentalLayout,
                forestPercent, desertPercent, grasslandPercent,
                tundraPercent, continents
        );
    }

    public TerrafexWorldSettings withGeneratedRegionRadiusBlocks(int value) {
        return copy(
                oceanCoveragePercent, continentCount, islandFrequencyPercent,
                mountainCoveragePercent, value,
                oceanSeparationBlocks, continentSizePercent,
                mountainReliefPercent, snowLineHeightBlocks,
                coastlineRuggednessPercent, riverDensityPercent,
                lakeFrequencyPercent, continentalLayout,
                forestPercent, desertPercent, grasslandPercent,
                tundraPercent, continents
        );
    }

    public TerrafexWorldSettings withOceanSeparationBlocks(int value) {
        return copy(
                oceanCoveragePercent, continentCount, islandFrequencyPercent,
                mountainCoveragePercent, generatedRegionRadiusBlocks,
                value, continentSizePercent,
                mountainReliefPercent, snowLineHeightBlocks,
                coastlineRuggednessPercent, riverDensityPercent,
                lakeFrequencyPercent, continentalLayout,
                forestPercent, desertPercent, grasslandPercent,
                tundraPercent, continents
        );
    }

    public TerrafexWorldSettings withContinentSizePercent(int value) {
        return copy(
                oceanCoveragePercent, continentCount, islandFrequencyPercent,
                mountainCoveragePercent, generatedRegionRadiusBlocks,
                oceanSeparationBlocks, value,
                mountainReliefPercent, snowLineHeightBlocks,
                coastlineRuggednessPercent, riverDensityPercent,
                lakeFrequencyPercent, continentalLayout,
                forestPercent, desertPercent, grasslandPercent,
                tundraPercent, continents
        );
    }

    public TerrafexWorldSettings withMountainReliefPercent(int value) {
        return copy(
                oceanCoveragePercent, continentCount, islandFrequencyPercent,
                mountainCoveragePercent, generatedRegionRadiusBlocks,
                oceanSeparationBlocks, continentSizePercent,
                value, snowLineHeightBlocks,
                coastlineRuggednessPercent, riverDensityPercent,
                lakeFrequencyPercent, continentalLayout,
                forestPercent, desertPercent, grasslandPercent,
                tundraPercent, continents
        );
    }

    public TerrafexWorldSettings withSnowLineHeightBlocks(int value) {
        return copy(
                oceanCoveragePercent, continentCount, islandFrequencyPercent,
                mountainCoveragePercent, generatedRegionRadiusBlocks,
                oceanSeparationBlocks, continentSizePercent,
                mountainReliefPercent, value,
                coastlineRuggednessPercent, riverDensityPercent,
                lakeFrequencyPercent, continentalLayout,
                forestPercent, desertPercent, grasslandPercent,
                tundraPercent, continents
        );
    }

    public TerrafexWorldSettings withCoastlineRuggednessPercent(int value) {
        return copy(
                oceanCoveragePercent, continentCount, islandFrequencyPercent,
                mountainCoveragePercent, generatedRegionRadiusBlocks,
                oceanSeparationBlocks, continentSizePercent,
                mountainReliefPercent, snowLineHeightBlocks,
                value, riverDensityPercent,
                lakeFrequencyPercent, continentalLayout,
                forestPercent, desertPercent, grasslandPercent,
                tundraPercent, continents
        );
    }

    public TerrafexWorldSettings withRiverDensityPercent(int value) {
        return copy(
                oceanCoveragePercent, continentCount, islandFrequencyPercent,
                mountainCoveragePercent, generatedRegionRadiusBlocks,
                oceanSeparationBlocks, continentSizePercent,
                mountainReliefPercent, snowLineHeightBlocks,
                coastlineRuggednessPercent, value,
                lakeFrequencyPercent, continentalLayout,
                forestPercent, desertPercent, grasslandPercent,
                tundraPercent, continents
        );
    }

    public TerrafexWorldSettings withLakeFrequencyPercent(int value) {
        return copy(
                oceanCoveragePercent, continentCount, islandFrequencyPercent,
                mountainCoveragePercent, generatedRegionRadiusBlocks,
                oceanSeparationBlocks, continentSizePercent,
                mountainReliefPercent, snowLineHeightBlocks,
                coastlineRuggednessPercent, riverDensityPercent,
                value, continentalLayout,
                forestPercent, desertPercent, grasslandPercent,
                tundraPercent, continents
        );
    }

    public TerrafexWorldSettings withContinentalLayout(
            ContinentalLayout value
    ) {
        return copy(
                oceanCoveragePercent, continentCount, islandFrequencyPercent,
                mountainCoveragePercent, generatedRegionRadiusBlocks,
                oceanSeparationBlocks, continentSizePercent,
                mountainReliefPercent, snowLineHeightBlocks,
                coastlineRuggednessPercent, riverDensityPercent,
                lakeFrequencyPercent, value,
                forestPercent, desertPercent, grasslandPercent,
                tundraPercent, continents
        );
    }

    public TerrafexWorldSettings withBiomePercent(
            BiomeCategory category,
            int value
    ) {
        int[] updated = redistribute(
                new int[]{
                        forestPercent,
                        desertPercent,
                        grasslandPercent,
                        tundraPercent
                },
                category.ordinal(),
                value
        );

        return copy(
                oceanCoveragePercent, continentCount,
                islandFrequencyPercent, mountainCoveragePercent,
                generatedRegionRadiusBlocks, oceanSeparationBlocks,
                continentSizePercent, mountainReliefPercent,
                snowLineHeightBlocks, coastlineRuggednessPercent,
                riverDensityPercent, lakeFrequencyPercent,
                continentalLayout,
                updated[0], updated[1], updated[2], updated[3],
                continents
        );
    }

    public TerrafexWorldSettings withContinentSettings(
            int index,
            ContinentSettings settings
    ) {
        if (index < 0 || index >= continents.size()) {
            throw new IndexOutOfBoundsException(
                    "Invalid continent index: " + index
            );
        }

        if (settings == null || settings.index() != index) {
            throw new IllegalArgumentException(
                    "Continent settings do not match the selected index."
            );
        }

        List<ContinentSettings> updated =
                new ArrayList<>(continents);

        updated.set(index, settings);

        return copy(
                oceanCoveragePercent, continentCount,
                islandFrequencyPercent, mountainCoveragePercent,
                generatedRegionRadiusBlocks, oceanSeparationBlocks,
                continentSizePercent, mountainReliefPercent,
                snowLineHeightBlocks, coastlineRuggednessPercent,
                riverDensityPercent, lakeFrequencyPercent,
                continentalLayout,
                forestPercent, desertPercent, grasslandPercent,
                tundraPercent, updated
        );
    }

    private TerrafexWorldSettings copy(
            int ocean,
            int count,
            int islands,
            int mountains,
            int radius,
            int separation,
            int size,
            int relief,
            int snowLine,
            int ruggedness,
            int rivers,
            int lakes,
            ContinentalLayout layout,
            int forest,
            int desert,
            int grassland,
            int tundra,
            List<ContinentSettings> profiles
    ) {
        return new TerrafexWorldSettings(
                ocean, count, islands, mountains, radius,
                separation, size, relief, snowLine, ruggedness,
                rivers, lakes, layout, forest, desert,
                grassland, tundra, profiles
        );
    }

    public double oceanCoverage() {
        return oceanCoveragePercent;
    }

    public double islandFrequency() {
        return islandFrequencyPercent;
    }

    public double mountainCoverage() {
        return mountainCoveragePercent;
    }

    public double forestCoverage() {
        return forestPercent;
    }

    public double desertCoverage() {
        return desertPercent;
    }

    public double grasslandCoverage() {
        return grasslandPercent;
    }

    public double tundraCoverage() {
        return tundraPercent;
    }
}
