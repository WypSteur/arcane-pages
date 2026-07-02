package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class RevealEntitiesAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		Vec3d origin = origin(context, spec);
		double radius = spec.value() > 0.0F ? spec.value() : Math.max(1.0D, context.spell().rangeBlocks());
		Box box = Box.of(origin, radius * 2.0D, radius * 2.0D, radius * 2.0D);

		for (LivingEntity entity : context.world().getEntitiesByClass(LivingEntity.class, box, entity -> entity.isAlive() && !entity.isSpectator())) {
			if (entity == context.player()) {
				continue;
			}

			if (entity.squaredDistanceTo(origin) <= radius * radius) {
				entity.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, spec.durationTicks(), 0, false, false, true), context.player());
			}
		}

		context.world().spawnParticles(ParticleTypes.SCULK_SOUL, origin.x, origin.y + 0.5D, origin.z, 20, radius * 0.25D, 0.4D, radius * 0.25D, 0.02D);
		context.world().playSound(null, origin.x, origin.y, origin.z, SoundEvents.BLOCK_SCULK_SENSOR_CLICKING, SoundCategory.PLAYERS, 0.8F, 1.2F);
		return SpellCastResult.ok();
	}

	private Vec3d origin(SpellCastContext context, SpellActionSpec spec) {
		if ("resolved_block".equals(spec.target()) && context.target().blockPos().isPresent()) {
			return Vec3d.ofCenter(context.target().blockPos().get());
		}
		if ("resolved_entity".equals(spec.target()) && context.target().entity().isPresent()) {
			return new Vec3d(context.target().entity().get().getX(), context.target().entity().get().getBodyY(0.5D), context.target().entity().get().getZ());
		}
		if (context.target().blockPos().isPresent()) {
			return Vec3d.ofCenter(context.target().blockPos().get());
		}
		if (context.target().entity().isPresent()) {
			return new Vec3d(context.target().entity().get().getX(), context.target().entity().get().getBodyY(0.5D), context.target().entity().get().getZ());
		}
		return new Vec3d(context.player().getX(), context.player().getBodyY(0.5D), context.player().getZ());
	}
}
