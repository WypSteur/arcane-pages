package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;

public class AreaDamageAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		if (spec.value() <= 0.0F) {
			return SpellCastResult.ok();
		}

		boolean includeCaster = "caster_and_nearby".equals(spec.target());
		boolean hostilesOnly = spec.target().contains("hostile");
		for (LivingEntity entity : NearbyLivingEntityCollector.collect(context, includeCaster, hostilesOnly)) {
			entity.damage(context.world(), damageSource(context, spec), spec.value());
			if (spec.durationTicks() > 0) {
				entity.setOnFireForTicks(spec.durationTicks());
			}
		}

		return SpellCastResult.ok();
	}

	private DamageSource damageSource(SpellCastContext context, SpellActionSpec spec) {
		String path = spec.effectId().getPath();
		if ("cactus".equals(path)) {
			return context.world().getDamageSources().cactus();
		}

		if ("fire".equals(path) || "in_fire".equals(path)) {
			return context.world().getDamageSources().inFire();
		}

		return context.world().getDamageSources().magic();
	}
}
