package com.terrafex.terrafexmod.worldgen;

import com.terrafex.terrafexmod.Terrafex;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public final class TerrafexChunkGenerators {

    private TerrafexChunkGenerators() {
    }

    public static void register() {
        Registry.register(
                BuiltInRegistries.CHUNK_GENERATOR,
                Terrafex.id("terrafex"),
                TerrafexChunkGenerator.CODEC
        );

        Terrafex.LOGGER.info(
                "Registered the Terrafex chunk generator."
        );
    }
}
