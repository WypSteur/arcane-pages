package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import io.github.wypsteur.arcane_pages.world.TemporaryMovementLockManager;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

public class ZeroGravityAction implements SpellAction {
	private static final double DEFAULT_LIFT_BLOCKS = 1.25D;

	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		Entity target = context.target().entity().orElse(null);
		if (target == null) {
			return SpellCastResult.silentFail();
		}

		double liftBlocks = spec.value() > 0.0F ? spec.value() : DEFAULT_LIFT_BLOCKS;
		Vec3d anchor = new Vec3d(target.getX(), target.getY() + liftBlocks, target.getZ());
		target.teleport(context.world(), anchor.x, anchor.y, anchor.z, java.util.Set.of(), target.getYaw(), target.getPitch(), false);
		target.setVelocity(0.0D, 0.0D, 0.0D);
		target.velocityDirty = true;
		target.fallDistance = 0.0F;

		TemporaryMovementLockManager.lockMovementAt(context.world(), target, anchor, spec.durationTicks());
		context.world().spawnParticles(ParticleTypes.PORTAL, anchor.x, anchor.y + target.getHeight() * 0.5D, anchor.z, 28, 0.35D, 0.55D, 0.35D, 0.03D);
		context.world().playSound(null, anchor.x, anchor.y, anchor.z, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.9F, 0.75F);
		return SpellCastResult.ok();
	}
}
