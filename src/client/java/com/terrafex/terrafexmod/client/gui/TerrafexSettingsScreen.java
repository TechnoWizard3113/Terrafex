package com.terrafex.terrafexmod.client.gui;

import com.terrafex.terrafexmod.client.TerrafexSettingsStore;
import com.terrafex.terrafexmod.config.TerrafexWorldSettings;
import com.terrafex.terrafexmod.config.TerrafexWorldSettings.BiomeMix;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class TerrafexSettingsScreen extends Screen {

    private static final int CONTROL_WIDTH = 360;
    private static final int CONTROL_HEIGHT = 20;
    private static final int FIRST_ROW_Y = 65;
    private static final int ROW_SPACING = 32;

    private final Screen parent;

    private TerrafexWorldSettings draft;

    public TerrafexSettingsScreen(Screen parent) {
        this(parent, TerrafexSettingsStore.get());
    }

    private TerrafexSettingsScreen(
            Screen parent,
            TerrafexWorldSettings initialSettings
    ) {
        super(Component.literal("Terrafex World Settings"));

        if (parent == null) {
            throw new IllegalArgumentException(
                    "Parent screen cannot be null."
            );
        }

        if (initialSettings == null) {
            throw new IllegalArgumentException(
                    "Initial settings cannot be null."
            );
        }

        this.parent = parent;
        this.draft = initialSettings;
    }

    @Override
    protected void init() {
        int controlX = (width - CONTROL_WIDTH) / 2;

        addRenderableWidget(
                CycleButton.<Integer>builder(
                                value -> Component.literal(value + "%"),
                                draft.oceanCoveragePercent()
                        )
                        .withValues(List.of(35, 45, 55, 65, 75))
                        .create(
                                controlX,
                                FIRST_ROW_Y,
                                CONTROL_WIDTH,
                                CONTROL_HEIGHT,
                                Component.literal("Ocean coverage"),
                                (button, value) -> draft =
                                        new TerrafexWorldSettings(
                                                value,
                                                draft.continentCount(),
                                                draft.islandFrequencyPercent(),
                                                draft.mountainCoveragePercent(),
                                                draft.biomeMix(),
                                                draft.generatedRegionRadiusBlocks()
                                        )
                        )
        );

        addRenderableWidget(
                CycleButton.<Integer>builder(
                                value -> Component.literal(value.toString()),
                                draft.continentCount()
                        )
                        .withValues(List.of(1, 2, 3, 4, 5, 6, 8, 10, 12))
                        .create(
                                controlX,
                                FIRST_ROW_Y + ROW_SPACING,
                                CONTROL_WIDTH,
                                CONTROL_HEIGHT,
                                Component.literal("Number of continents"),
                                (button, value) -> draft =
                                        new TerrafexWorldSettings(
                                                draft.oceanCoveragePercent(),
                                                value,
                                                draft.islandFrequencyPercent(),
                                                draft.mountainCoveragePercent(),
                                                draft.biomeMix(),
                                                draft.generatedRegionRadiusBlocks()
                                        )
                        )
        );

        addRenderableWidget(
                CycleButton.<Integer>builder(
                                value -> Component.literal(value + "%"),
                                draft.islandFrequencyPercent()
                        )
                        .withValues(List.of(0, 5, 10, 15, 20, 25, 30, 40, 50))
                        .create(
                                controlX,
                                FIRST_ROW_Y + ROW_SPACING * 2,
                                CONTROL_WIDTH,
                                CONTROL_HEIGHT,
                                Component.literal("Island frequency"),
                                (button, value) -> draft =
                                        new TerrafexWorldSettings(
                                                draft.oceanCoveragePercent(),
                                                draft.continentCount(),
                                                value,
                                                draft.mountainCoveragePercent(),
                                                draft.biomeMix(),
                                                draft.generatedRegionRadiusBlocks()
                                        )
                        )
        );

        addRenderableWidget(
                CycleButton.<Integer>builder(
                                value -> Component.literal(value + "%"),
                                draft.mountainCoveragePercent()
                        )
                        .withValues(List.of(0, 5, 10, 12, 15, 20, 25, 30, 40, 50))
                        .create(
                                controlX,
                                FIRST_ROW_Y + ROW_SPACING * 3,
                                CONTROL_WIDTH,
                                CONTROL_HEIGHT,
                                Component.literal("Mountain coverage"),
                                (button, value) -> draft =
                                        new TerrafexWorldSettings(
                                                draft.oceanCoveragePercent(),
                                                draft.continentCount(),
                                                draft.islandFrequencyPercent(),
                                                value,
                                                draft.biomeMix(),
                                                draft.generatedRegionRadiusBlocks()
                                        )
                        )
        );

        addRenderableWidget(
                CycleButton.<BiomeMix>builder(
                                value -> Component.literal(value.displayName()),
                                draft.biomeMix()
                        )
                        .withValues(BiomeMix.values())
                        .create(
                                controlX,
                                FIRST_ROW_Y + ROW_SPACING * 4,
                                CONTROL_WIDTH,
                                CONTROL_HEIGHT,
                                Component.literal("Biome distribution"),
                                (button, value) -> draft =
                                        new TerrafexWorldSettings(
                                                draft.oceanCoveragePercent(),
                                                draft.continentCount(),
                                                draft.islandFrequencyPercent(),
                                                draft.mountainCoveragePercent(),
                                                value,
                                                draft.generatedRegionRadiusBlocks()
                                        )
                        )
        );

        addRenderableWidget(
                CycleButton.<Integer>builder(
                                value -> Component.literal(
                                        String.format("%,d blocks", value)
                                ),
                                draft.generatedRegionRadiusBlocks()
                        )
                        .withValues(List.of(
                                10_000,
                                20_000,
                                30_000,
                                50_000,
                                75_000,
                                100_000
                        ))
                        .create(
                                controlX,
                                FIRST_ROW_Y + ROW_SPACING * 5,
                                CONTROL_WIDTH,
                                CONTROL_HEIGHT,
                                Component.literal("Generated region radius"),
                                (button, value) -> draft =
                                        new TerrafexWorldSettings(
                                                draft.oceanCoveragePercent(),
                                                draft.continentCount(),
                                                draft.islandFrequencyPercent(),
                                                draft.mountainCoveragePercent(),
                                                draft.biomeMix(),
                                                value
                                        )
                        )
        );

        int buttonWidth = 100;
        int buttonY = height - 35;

        addRenderableWidget(
                Button.builder(
                        Component.literal("Done"),
                        button -> saveAndReturn()
                ).bounds(
                        width / 2 - 155,
                        buttonY,
                        buttonWidth,
                        20
                ).build()
        );

        addRenderableWidget(
                Button.builder(
                        Component.literal("Reset"),
                        button -> minecraft.setScreenAndShow(
                                new TerrafexSettingsScreen(
                                        parent,
                                        TerrafexWorldSettings.defaults()
                                )
                        )
                ).bounds(
                        width / 2 - 50,
                        buttonY,
                        buttonWidth,
                        20
                ).build()
        );

        addRenderableWidget(
                Button.builder(
                        Component.literal("Cancel"),
                        button -> onClose()
                ).bounds(
                        width / 2 + 55,
                        buttonY,
                        buttonWidth,
                        20
                ).build()
        );
    }

    private void saveAndReturn() {
        TerrafexSettingsStore.set(draft);
        minecraft.setScreenAndShow(parent);
    }

    @Override
    public void onClose() {
        minecraft.setScreenAndShow(parent);
    }
}
