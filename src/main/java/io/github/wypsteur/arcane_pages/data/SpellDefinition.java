package io.github.wypsteur.arcane_pages.data;

import net.minecraft.util.Identifier;

import java.util.List;

public record SpellDefinition(
	Identifier id,
	String spellName,
	String essence,
	String form,
	String targetType,
	double rangeBlocks,
	Identifier cooldownGroup,
	int cooldownTicks,
	int maxCharge,
	int chargeCost,
	List<SpellActionSpec> actions
) {
	public SpellbookData createInitialSpellbookData() {
		return new SpellbookData(id, maxCharge, maxCharge, false, java.util.Optional.empty());
	}
}
