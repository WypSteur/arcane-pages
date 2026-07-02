package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

public class KnockbackEntityAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		Entity target = context.target().entity().orElse(null);
		if (target == null) {
			return SpellCastResult.silentFail();
		}

		double strength = Math.max(0.0D, spec.value());
		Vec3d direction = new Vec3d(target.getX() - context.player().getX(), 0.0D, target.getZ() - context.player().getZ());
		if (direction.lengthSquared() < 0.0001D) {
			direction = context.player().getRotationVec(1.0F).multiply(1.0D, 0.0D, 1.0D);
		}
		direction = direction.normalize();

		if (target instanceof LivingEntity livingEntity) {
			livingEntity.takeKnockback(strength, -direction.x, -direction.z);
		} else {
			target.addVelocity(direction.x * strength, 0.1D, direction.z * strength);
			target.velocityDirty = true;
		}

		context.world().spawnParticles(ParticleTypes.REVERSE_PORTAL, target.getX(), target.getBodyY(0.5D), target.getZ(), 22, 0.35D, 0.35D, 0.35D, 0.05D);
		context.world().playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.7F, 0.55F);
		return SpellCastResult.ok();
	}
}
