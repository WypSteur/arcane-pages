package io.github.wypsteur.arcane_pages;

import io.github.wypsteur.arcane_pages.registry.ModComponents;
import io.github.wypsteur.arcane_pages.registry.ModCommands;
import io.github.wypsteur.arcane_pages.registry.ModEntities;
import io.github.wypsteur.arcane_pages.registry.ModItemGroups;
import io.github.wypsteur.arcane_pages.registry.ModItems;
import io.github.wypsteur.arcane_pages.interaction.LecternBindingHandler;
import io.github.wypsteur.arcane_pages.registry.ModScreenHandlers;
import io.github.wypsteur.arcane_pages.spell.SpellRegistry;
import io.github.wypsteur.arcane_pages.world.TemporaryBlockManager;
import io.github.wypsteur.arcane_pages.world.TemporaryBriarwakeManager;
import io.github.wypsteur.arcane_pages.world.TemporaryFroststepManager;
import io.github.wypsteur.arcane_pages.world.TemporaryMovementLockManager;
import io.github.wypsteur.arcane_pages.world.TemporarySigilManager;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ArcanePagesMod implements ModInitializer {
	public static final String MOD_ID = "arcane_pages";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModComponents.register();
		ModEntities.register();
		SpellRegistry.register();
		ModItems.register();
		ModScreenHandlers.register();
		ModItemGroups.register();
		ModCommands.register();
		LecternBindingHandler.register();
		TemporaryBlockManager.register();
		TemporaryBriarwakeManager.register();
		TemporaryFroststepManager.register();
		TemporaryMovementLockManager.register();
		TemporarySigilManager.register();

		LOGGER.info("Arcane Pages: Spellbooks initialized.");
	}

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}
}
