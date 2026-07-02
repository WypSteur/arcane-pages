package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.block.BlockState;
import net.minecraft.block.Fertilizable;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;

public class TryGrowthAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		LivingEntity entity = context.target().entity()
			.filter(LivingEntity.class::isInstance)
			.map(LivingEntity.class::cast)
			.orElse(null);
		if (entity != null) {
			entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, spec.durationTicks(), spec.amplifier(), false, false, true), context.player());
			context.world().spawnParticles(ParticleTypes.SPORE_BLOSSOM_AIR, entity.getX(), entity.getBodyY(0.5D), entity.getZ(), 18, 0.35D, 0.45D, 0.35D, 0.02D);
			return SpellCastResult.ok();
		}

		BlockPos pos = context.target().blockPos().orElse(null);
		if (pos == null) {
			return SpellCastResult.silentFail();
		}

		BlockState state = context.world().getBlockState(pos);
		if (!(state.getBlock() instanceof Fertilizable fertilizable)
			|| !fertilizable.isFertilizable(context.world(), pos, state)
			|| !fertilizable.canGrow(context.world(), context.world().getRandom(), pos, state)) {
			return SpellCastResult.silentFail();
		}

		fertilizable.grow(context.world(), context.world().getRandom(), pos, state);
		context.world().spawnParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5D, pos.getY() + 0.7D, pos.getZ() + 0.5D, 12, 0.35D, 0.35D, 0.35D, 0.02D);
		context.world().playSound(null, pos, SoundEvents.ITEM_BONE_MEAL_USE, SoundCategory.BLOCKS, 0.7F, 1.35F);
		return SpellCastResult.ok();
	}
}
