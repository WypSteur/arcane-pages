package io.github.wypsteur.arcane_pages.spell;

import net.minecraft.text.Text;

import java.util.Optional;

public record SpellCastResult(boolean success, Optional<Text> message) {
	public static SpellCastResult ok() {
		return new SpellCastResult(true, Optional.empty());
	}

	public static SpellCastResult fail(Text message) {
		return new SpellCastResult(false, Optional.of(message));
	}

	public static SpellCastResult silentFail() {
		return new SpellCastResult(false, Optional.empty());
	}
}
