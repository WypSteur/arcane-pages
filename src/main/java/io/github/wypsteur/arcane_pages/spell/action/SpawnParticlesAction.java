package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;

public class SpawnParticlesAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		Vec3d start = context.player().getEyePos();
		Vec3d end = context.target().destination()
			.orElse(start.add(context.player().getRotationVec(1.0F).multiply(context.spell().rangeBlocks())));

		Vec3d delta = end.subtract(start);
		for (int index = 1; index <= 8; index++) {
			Vec3d pos = start.add(delta.multiply(index / 8.0D));
			context.world().spawnParticles(ParticleTypes.SONIC_BOOM, pos.x, pos.y, pos.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
		}

		return SpellCastResult.ok();
	}
}
