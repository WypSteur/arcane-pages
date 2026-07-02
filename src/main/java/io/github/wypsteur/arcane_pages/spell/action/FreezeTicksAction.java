package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.entity.Entity;

public class FreezeTicksAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		Entity target = context.target().entity().orElse(null);
		if (target == null || !target.canFreeze()) {
			return SpellCastResult.ok();
		}

		target.setFrozenTicks(Math.max(target.getFrozenTicks(), spec.durationTicks()));
		return SpellCastResult.ok();
	}
}
