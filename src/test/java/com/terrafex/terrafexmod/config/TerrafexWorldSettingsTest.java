package com.terrafex.terrafexmod.config;

import com.terrafex.terrafexmod.config.TerrafexWorldSettings.BiomeCategory;
import com.terrafex.terrafexmod.config.TerrafexWorldSettings.ContinentSettings;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TerrafexWorldSettingsTest {

    @Test
    void defaultsHaveBiomePercentagesThatTotal100() {
        TerrafexWorldSettings settings =
                TerrafexWorldSettings.defaults();

        assertEquals(
                100,
                settings.forestPercent()
                        + settings.desertPercent()
                        + settings.grasslandPercent()
                        + settings.tundraPercent()
        );
    }

    @Test
    void everyContinentHasIndependentBiomePercentages() {
        TerrafexWorldSettings settings =
                TerrafexWorldSettings.defaults();

        for (ContinentSettings continent : settings.continents()) {
            assertEquals(
                    100,
                    continent.forestPercent()
                            + continent.desertPercent()
                            + continent.grasslandPercent()
                            + continent.tundraPercent()
            );
        }
    }

    @Test
    void changingGlobalBiomePercentageKeepsTotalAt100() {
        TerrafexWorldSettings settings =
                TerrafexWorldSettings.defaults()
                        .withBiomePercent(
                                BiomeCategory.FOREST,
                                70
                        );

        assertEquals(70, settings.forestPercent());

        assertEquals(
                100,
                settings.forestPercent()
                        + settings.desertPercent()
                        + settings.grasslandPercent()
                        + settings.tundraPercent()
        );
    }

    @Test
    void changingEachBiomeKeepsTotalAt100() {
        TerrafexWorldSettings settings =
                TerrafexWorldSettings.defaults();

        for (BiomeCategory category : BiomeCategory.values()) {
            settings = settings.withBiomePercent(
                    category,
                    25
            );

            assertEquals(
                    100,
                    settings.forestPercent()
                            + settings.desertPercent()
                            + settings.grasslandPercent()
                            + settings.tundraPercent()
            );
        }
    }

    @Test
    void continentCountMatchesNumberOfProfiles() {
        TerrafexWorldSettings settings =
                TerrafexWorldSettings.defaults()
                        .withContinentCount(7);

        assertEquals(7, settings.continentCount());
        assertEquals(7, settings.continents().size());
    }

    @Test
    void changingOneContinentDoesNotChangeAnother() {
        TerrafexWorldSettings settings =
                TerrafexWorldSettings.defaults();

        ContinentSettings secondBefore =
                settings.continents().get(1);

        ContinentSettings firstUpdated =
                settings.continents().get(0)
                        .withSizePercent(150);

        settings = settings.withContinentSettings(
                0,
                firstUpdated
        );

        assertEquals(
                150,
                settings.continents().get(0).sizePercent()
        );

        assertEquals(
                secondBefore,
                settings.continents().get(1)
        );
    }

    @Test
    void continentBiomeChangesRemainIndependent() {
        TerrafexWorldSettings settings =
                TerrafexWorldSettings.defaults();

        ContinentSettings first =
                settings.continents().get(0);

        ContinentSettings updated = first.withBiomePercent(
                BiomeCategory.DESERT,
                60
        );

        settings = settings.withContinentSettings(
                0,
                updated
        );

        assertEquals(
                60,
                settings.continents().get(0).desertPercent()
        );

        assertEquals(
                15,
                settings.continents().get(1).desertPercent()
        );
    }

    @Test
    void rejectsBiomePercentagesThatDoNotTotal100() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TerrafexWorldSettings.ContinentSettings(
                        0,
                        100,
                        15,
                        30,
                        20,
                        30,
                        5
                )
        );
    }

    @Test
    void rejectsContinentCountThatDoesNotMatchProfiles() {
        TerrafexWorldSettings defaults =
                TerrafexWorldSettings.defaults();

        assertThrows(
                IllegalArgumentException.class,
                () -> new TerrafexWorldSettings(
                        defaults.oceanCoveragePercent(),
                        5,
                        defaults.islandFrequencyPercent(),
                        defaults.mountainCoveragePercent(),
                        defaults.generatedRegionRadiusBlocks(),
                        defaults.oceanSeparationBlocks(),
                        defaults.continentSizePercent(),
                        defaults.mountainReliefPercent(),
                        defaults.snowLineHeightBlocks(),
                        defaults.coastlineRuggednessPercent(),
                        defaults.riverDensityPercent(),
                        defaults.lakeFrequencyPercent(),
                        defaults.continentalLayout(),
                        defaults.forestPercent(),
                        defaults.desertPercent(),
                        defaults.grasslandPercent(),
                        defaults.tundraPercent(),
                        defaults.continents()
                )
        );
    }
}
