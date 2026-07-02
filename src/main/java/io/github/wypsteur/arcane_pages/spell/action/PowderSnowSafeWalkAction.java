package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import io.github.wypsteur.arcane_pages.world.TemporaryFroststepManager;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

public class PowderSnowSafeWalkAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		LivingEntity target = "caster".equals(spec.target())
			? context.player()
			: context.target().entity().filter(LivingEntity.class::isInstance).map(LivingEntity.class::cast).orElse(null);
		if (target == null) {
			return SpellCastResult.silentFail();
		}

		TemporaryFroststepManager.apply(context.world(), target, spec.durationTicks());
		context.world().spawnParticles(ParticleTypes.SNOWFLAKE, target.getX(), target.getBodyY(0.5D), target.getZ(), 18, 0.35D, 0.45D, 0.35D, 0.02D);
		context.world().playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.BLOCK_POWDER_SNOW_STEP, SoundCategory.PLAYERS, 0.8F, 0.75F);
		return SpellCastResult.ok();
	}
}
