package io.github.wypsteur.arcane_pages.registry;

import io.github.wypsteur.arcane_pages.ArcanePagesMod;
import io.github.wypsteur.arcane_pages.screen.LecternBindingScreenHandler;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandlerType;

public final class ModScreenHandlers {
	public static final ScreenHandlerType<LecternBindingScreenHandler> LECTERN_BINDING = Registry.register(
		Registries.SCREEN_HANDLER,
		ArcanePagesMod.id("lectern_binding"),
		new ScreenHandlerType<>(LecternBindingScreenHandler::new, FeatureFlags.VANILLA_FEATURES)
	);

	private ModScreenHandlers() {
	}

	public static void register() {
		ArcanePagesMod.LOGGER.debug("Registered Arcane Pages screen handlers.");
	}
}
