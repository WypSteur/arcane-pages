package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.entity.LivingEntity;

public class FreezeNearbyTicksAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		boolean includeCaster = "caster_and_nearby".equals(spec.target());
		for (LivingEntity entity : NearbyLivingEntityCollector.collect(context, includeCaster)) {
			if (entity.canFreeze()) {
				entity.setFrozenTicks(Math.max(entity.getFrozenTicks(), spec.durationTicks()));
			}
		}

		return SpellCastResult.ok();
	}
}
