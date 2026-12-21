package com.terrafex.terrafexmod.mixin.client;

import com.terrafex.terrafexmod.Terrafex;
import com.terrafex.terrafexmod.client.gui.TerrafexSettingsScreen;

import net.minecraft.client.gui.screens.worldselection.PresetEditor;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.presets.WorldPreset;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldCreationUiState.class)
public abstract class WorldCreationUiStateMixin {

    private static final ResourceKey<WorldPreset> TERRAFEX_PRESET =
            ResourceKey.create(
                    Registries.WORLD_PRESET,
                    Terrafex.id("terrafex")
            );

    @Inject(
            method = "getPresetEditor",
            at = @At("HEAD"),
            cancellable = true
    )
    private void terrafex$providePresetEditor(
            CallbackInfoReturnable<PresetEditor> cir
    ) {
        WorldCreationUiState state =
                (WorldCreationUiState) (Object) this;

        var selectedPreset = state.getWorldType().preset();

        if (
                selectedPreset != null
                        && selectedPreset.unwrapKey()
                        .filter(TERRAFEX_PRESET::equals)
                        .isPresent()
        ) {
            cir.setReturnValue(
                    (parent, settings) ->
                            new TerrafexSettingsScreen(parent)
            );
        }
    }
}
