package com.terrafex.terrafexmod.client;

import net.fabricmc.api.ClientModInitializer;

public final class TerrafexClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		TerrafexPresetEditor.register();
	}
}