package io.github.wypsteur.arcane_pages.data;

import net.minecraft.util.Identifier;

public record SpellActionSpec(
	String type,
	Identifier effectId,
	int durationTicks,
	int amplifier,
	float value,
	String target
) {
}
