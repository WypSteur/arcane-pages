package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class RaycastDamageAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		if (spec.value() <= 0.0F) {
			return SpellCastResult.ok();
		}

		Vec3d start = context.player().getEyePos();
		Vec3d end = context.target().destination()
			.orElse(start.add(context.player().getRotationVec(1.0F).multiply(context.spell().rangeBlocks())));
		Vec3d ray = end.subtract(start);
		Box searchBox = context.player().getBoundingBox().stretch(ray).expand(1.5D);

		for (Entity entity : context.world().getOtherEntities(context.player(), searchBox, entity -> !entity.isSpectator() && entity.canHit() && entity.isAlive())) {
			Box entityBox = entity.getBoundingBox().expand(Math.max(0.5D, entity.getTargetingMargin()));
			if (entityBox.raycast(start, end).isPresent()) {
				entity.damage(context.world(), context.world().getDamageSources().sonicBoom(context.player()), spec.value());
			}
		}

		return SpellCastResult.ok();
	}
}
