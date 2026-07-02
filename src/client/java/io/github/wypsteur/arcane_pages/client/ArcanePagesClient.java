package io.github.wypsteur.arcane_pages.client;

import io.github.wypsteur.arcane_pages.client.screen.LecternBindingScreen;
import io.github.wypsteur.arcane_pages.registry.ModEntities;
import io.github.wypsteur.arcane_pages.registry.ModScreenHandlers;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;

public class ArcanePagesClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRendererRegistry.register(ModEntities.SEED_PROJECTILE, FlyingItemEntityRenderer::new);
		HandledScreens.register(ModScreenHandlers.LECTERN_BINDING, LecternBindingScreen::new);
	}
}
