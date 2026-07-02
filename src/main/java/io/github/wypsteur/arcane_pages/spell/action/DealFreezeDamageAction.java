package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.entity.Entity;

public class DealFreezeDamageAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		Entity target = context.target().entity().orElse(null);
		if (target != null && spec.value() > 0.0F) {
			target.damage(context.world(), context.world().getDamageSources().freeze(), spec.value());
		}

		return SpellCastResult.ok();
	}
}
