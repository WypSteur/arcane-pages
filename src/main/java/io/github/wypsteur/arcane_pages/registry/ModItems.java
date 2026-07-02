package io.github.wypsteur.arcane_pages.registry;

import io.github.wypsteur.arcane_pages.ArcanePagesMod;
import io.github.wypsteur.arcane_pages.data.KnowledgeUnlockData;
import io.github.wypsteur.arcane_pages.data.SpellPageData;
import io.github.wypsteur.arcane_pages.data.SpellDefinition;
import io.github.wypsteur.arcane_pages.data.SpellbookData;
import io.github.wypsteur.arcane_pages.item.DischargedSpellbookItem;
import io.github.wypsteur.arcane_pages.item.KnowledgeBookItem;
import io.github.wypsteur.arcane_pages.item.SpellbookItem;
import io.github.wypsteur.arcane_pages.spell.SpellRegistry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class ModItems {
	public static final List<Identifier> PAGE_RECIPE_UNLOCKS = List.of(
		ArcanePagesMod.id("fire_essence_page"),
		ArcanePagesMod.id("frost_essence_page"),
		ArcanePagesMod.id("growth_essence_page"),
		ArcanePagesMod.id("light_essence_page"),
		ArcanePagesMod.id("ender_essence_page"),
		ArcanePagesMod.id("echo_essence_page"),
		ArcanePagesMod.id("cleanse_essence_page"),
		ArcanePagesMod.id("self_form_page"),
		ArcanePagesMod.id("touch_form_page"),
		ArcanePagesMod.id("bolt_form_page"),
		ArcanePagesMod.id("aura_form_page"),
		ArcanePagesMod.id("sigil_form_page")
	);

	public static final Item ARCANE_PAPER = register(
		"arcane_paper",
		Item::new
	);

	public static final Item KNOWLEDGE_BOOK = register(
		"knowledge_book",
		settings -> new KnowledgeBookItem(settings.maxCount(1).rarity(Rarity.UNCOMMON))
	);

	public static final Item FIRE_ESSENCE_PAGE = registerEssencePage("fire");
	public static final Item FROST_ESSENCE_PAGE = registerEssencePage("frost");
	public static final Item GROWTH_ESSENCE_PAGE = registerEssencePage("growth");
	public static final Item LIGHT_ESSENCE_PAGE = registerEssencePage("light");
	public static final Item ENDER_ESSENCE_PAGE = registerEssencePage("ender");
	public static final Item ECHO_ESSENCE_PAGE = registerEssencePage("echo");
	public static final Item CLEANSE_ESSENCE_PAGE = registerEssencePage("cleanse");

	public static final Item SELF_FORM_PAGE = registerFormPage("self");
	public static final Item TOUCH_FORM_PAGE = registerFormPage("touch");
	public static final Item BOLT_FORM_PAGE = registerFormPage("bolt");
	public static final Item AURA_FORM_PAGE = registerFormPage("aura");
	public static final Item SIGIL_FORM_PAGE = registerFormPage("sigil");

	public static final Item REDSTONE_MODIFIED_INK = register(
		"redstone_modified_ink",
		Item::new
	);

	public static final Item GLOWSTONE_MODIFIED_INK = register(
		"glowstone_modified_ink",
		Item::new
	);

	public static final Item QUARTZ_MODIFIED_INK = register(
		"quartz_modified_ink",
		Item::new
	);

	public static final Item FERMENTED_EYE_MODIFIED_INK = register(
		"fermented_eye_modified_ink",
		Item::new
	);

	public static final Item SPELLBOOK = register(
		"spellbook",
		settings -> new SpellbookItem(settings.maxCount(1).rarity(Rarity.UNCOMMON))
	);

	public static final Item DISCHARGED_SPELLBOOK = register(
		"discharged_spellbook",
		settings -> new DischargedSpellbookItem(settings.maxCount(1).rarity(Rarity.UNCOMMON).enchantable(10))
	);

	private ModItems() {
	}

	public static void register() {
		ArcanePagesMod.LOGGER.debug("Registered Arcane Pages items.");
	}

	private static Item register(String path, ItemFactory factory) {
		RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, ArcanePagesMod.id(path));
		Item.Settings settings = new Item.Settings().registryKey(key);
		return Registry.register(Registries.ITEM, key, factory.create(settings));
	}

	private static Item registerEssencePage(String essence) {
		String path = essence + "_essence_page";
		return register(
			path,
			settings -> new Item(settings.component(ModComponents.SPELL_PAGE_DATA, new SpellPageData(
				"essence",
				ArcanePagesMod.id(path),
				Optional.of(ArcanePagesMod.id(essence)),
				Optional.empty(),
				Optional.empty()
			)))
		);
	}

	private static Item registerFormPage(String form) {
		String path = form + "_form_page";
		return register(
			path,
			settings -> new Item(settings.component(ModComponents.SPELL_PAGE_DATA, new SpellPageData(
				"form",
				ArcanePagesMod.id(path),
				Optional.empty(),
				Optional.of(ArcanePagesMod.id(form)),
				Optional.empty()
			)))
		);
	}

	public static ItemStack createSpellbookStack(SpellDefinition spell) {
		ItemStack stack = new ItemStack(SPELLBOOK);
		stack.set(ModComponents.SPELLBOOK_DATA, spell.createInitialSpellbookData());
		stack.set(DataComponentTypes.ITEM_MODEL, spellbookModelId(spell));
		return stack;
	}

	public static ItemStack createKnowledgeBookStack(Identifier recipeId) {
		ItemStack stack = new ItemStack(KNOWLEDGE_BOOK);
		stack.set(ModComponents.KNOWLEDGE_UNLOCK_DATA, new KnowledgeUnlockData(Set.of(recipeId)));
		stack.set(DataComponentTypes.ITEM_MODEL, Identifier.ofVanilla("knowledge_book"));
		return stack;
	}

	public static ItemStack createDischargedSpellbookStack(SpellDefinition spell) {
		ItemStack stack = new ItemStack(DISCHARGED_SPELLBOOK);
		stack.set(ModComponents.SPELLBOOK_DATA, new SpellbookData(
			spell.id(),
			0,
			spell.maxCharge(),
			true,
			Optional.empty()
		));
		stack.set(DataComponentTypes.ITEM_MODEL, ArcanePagesMod.id("discharged_spellbook"));
		return stack;
	}

	private static Identifier spellbookModelId(SpellDefinition spell) {
		return ArcanePagesMod.id(spell.essence() + "_spellbook");
	}

	@FunctionalInterface
	private interface ItemFactory {
		Item create(Item.Settings settings);
	}
}
