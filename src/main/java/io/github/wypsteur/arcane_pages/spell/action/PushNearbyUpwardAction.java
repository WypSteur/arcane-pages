package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

public class PushNearbyUpwardAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		boolean includeCaster = "caster_and_nearby".equals(spec.target());
		double strength = Math.max(0.0D, spec.value());
		for (LivingEntity entity : NearbyLivingEntityCollector.collect(context, includeCaster)) {
			Vec3d velocity = entity.getVelocity();
			entity.setVelocity(velocity.x, Math.max(velocity.y, strength), velocity.z);
			entity.velocityDirty = true;
			entity.fallDistance = 0.0F;
		}

		return SpellCastResult.ok();
	}
}
