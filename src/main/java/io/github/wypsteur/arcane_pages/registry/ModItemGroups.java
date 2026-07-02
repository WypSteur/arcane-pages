package io.github.wypsteur.arcane_pages.registry;

import io.github.wypsteur.arcane_pages.ArcanePagesMod;
import io.github.wypsteur.arcane_pages.data.SpellDefinition;
import io.github.wypsteur.arcane_pages.spell.SpellRegistry;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;

public final class ModItemGroups {
	public static final RegistryKey<ItemGroup> ARCANE_PAGES = RegistryKey.of(
		RegistryKeys.ITEM_GROUP,
		ArcanePagesMod.id("arcane_pages")
	);

	private ModItemGroups() {
	}

	public static void register() {
		Registry.register(
			Registries.ITEM_GROUP,
			ARCANE_PAGES,
			FabricItemGroup.builder()
				.displayName(Text.translatable("itemGroup.arcane_pages.arcane_pages"))
				.icon(() -> ModItems.createSpellbookStack(SpellRegistry.getDebugSpell()))
				.entries((context, entries) -> {
					entries.add(ModItems.ARCANE_PAPER);
					entries.add(ModItems.KNOWLEDGE_BOOK);
					entries.add(ModItems.FIRE_ESSENCE_PAGE);
					entries.add(ModItems.FROST_ESSENCE_PAGE);
					entries.add(ModItems.GROWTH_ESSENCE_PAGE);
					entries.add(ModItems.LIGHT_ESSENCE_PAGE);
					entries.add(ModItems.ENDER_ESSENCE_PAGE);
					entries.add(ModItems.ECHO_ESSENCE_PAGE);
					entries.add(ModItems.CLEANSE_ESSENCE_PAGE);
					entries.add(ModItems.SELF_FORM_PAGE);
					entries.add(ModItems.TOUCH_FORM_PAGE);
					entries.add(ModItems.BOLT_FORM_PAGE);
					entries.add(ModItems.AURA_FORM_PAGE);
					entries.add(ModItems.SIGIL_FORM_PAGE);
					entries.add(ModItems.REDSTONE_MODIFIED_INK);
					entries.add(ModItems.GLOWSTONE_MODIFIED_INK);
					entries.add(ModItems.QUARTZ_MODIFIED_INK);
					entries.add(ModItems.FERMENTED_EYE_MODIFIED_INK);

					for (net.minecraft.util.Identifier recipeId : ModItems.PAGE_RECIPE_UNLOCKS) {
						entries.add(ModItems.createKnowledgeBookStack(recipeId));
					}

					for (SpellDefinition spell : SpellRegistry.all()) {
						entries.add(ModItems.createSpellbookStack(spell));
					}

					entries.add(ModItems.createDischargedSpellbookStack(SpellRegistry.getDebugSpell()));
				})
				.build()
		);

		ArcanePagesMod.LOGGER.debug("Registered Arcane Pages item group.");
	}
}
