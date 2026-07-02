package io.github.wypsteur.arcane_pages.registry;

import io.github.wypsteur.arcane_pages.ArcanePagesMod;
import io.github.wypsteur.arcane_pages.data.KnowledgeUnlockData;
import io.github.wypsteur.arcane_pages.data.SpellPageData;
import io.github.wypsteur.arcane_pages.data.SpellbookData;
import net.minecraft.component.ComponentType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModComponents {
	public static final ComponentType<SpellbookData> SPELLBOOK_DATA = Registry.register(
		Registries.DATA_COMPONENT_TYPE,
		ArcanePagesMod.id("spellbook_data"),
		ComponentType.<SpellbookData>builder()
			.codec(SpellbookData.CODEC)
			.packetCodec(SpellbookData.PACKET_CODEC)
			.cache()
			.build()
	);

	public static final ComponentType<SpellPageData> SPELL_PAGE_DATA = Registry.register(
		Registries.DATA_COMPONENT_TYPE,
		ArcanePagesMod.id("spell_page_data"),
		ComponentType.<SpellPageData>builder()
			.codec(SpellPageData.CODEC)
			.packetCodec(SpellPageData.PACKET_CODEC)
			.cache()
			.build()
	);

	public static final ComponentType<KnowledgeUnlockData> KNOWLEDGE_UNLOCK_DATA = Registry.register(
		Registries.DATA_COMPONENT_TYPE,
		ArcanePagesMod.id("knowledge_unlock_data"),
		ComponentType.<KnowledgeUnlockData>builder()
			.codec(KnowledgeUnlockData.CODEC)
			.packetCodec(KnowledgeUnlockData.PACKET_CODEC)
			.cache()
			.build()
	);

	private ModComponents() {
	}

	public static void register() {
		ArcanePagesMod.LOGGER.debug("Registered Arcane Pages data components.");
	}
}
