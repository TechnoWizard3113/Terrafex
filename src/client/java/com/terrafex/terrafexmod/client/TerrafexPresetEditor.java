package com.terrafex.terrafexmod.client;

import com.terrafex.terrafexmod.Terrafex;
import com.terrafex.terrafexmod.client.gui.TerrafexSettingsScreen;

import net.minecraft.client.gui.screens.worldselection.PresetEditor;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.presets.WorldPreset;

import java.util.Optional;

public final class TerrafexPresetEditor {

    private TerrafexPresetEditor() {
    }

    public static void register() {
        ResourceKey<WorldPreset> terrafexPreset =
                ResourceKey.create(
                        Registries.WORLD_PRESET,
                        Terrafex.id("terrafex")
                );

        PresetEditor.EDITORS.put(
                Optional.of(terrafexPreset),
                (parent, settings) ->
                        new TerrafexSettingsScreen(parent)
        );

        Terrafex.LOGGER.info(
                "Registered the Terrafex world preset editor."
        );
    }
}
