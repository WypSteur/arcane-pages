package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.block.AbstractCandleBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CampfireBlock;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;

public class ExtinguishNearbyAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		boolean includeCaster = "caster_and_nearby".equals(spec.target());
		for (LivingEntity entity : NearbyLivingEntityCollector.collect(context, includeCaster)) {
			entity.extinguish();
		}

		int radius = (int) Math.ceil(Math.max(0.0D, context.spell().rangeBlocks()));
		BlockPos center = context.player().getBlockPos();
		for (BlockPos pos : BlockPos.iterate(center.add(-radius, -1, -radius), center.add(radius, radius, radius))) {
			if (pos.getSquaredDistance(center) > radius * radius) {
				continue;
			}

			BlockState state = context.world().getBlockState(pos);
			if (state.isIn(net.minecraft.registry.tag.BlockTags.FIRE)) {
				context.world().removeBlock(pos, false);
			} else if (CampfireBlock.isLitCampfire(state)) {
				context.world().setBlockState(pos, state.with(CampfireBlock.LIT, false), Block.NOTIFY_ALL);
			} else if (state.contains(AbstractCandleBlock.LIT) && Boolean.TRUE.equals(state.get(AbstractCandleBlock.LIT))) {
				context.world().setBlockState(pos, state.with(AbstractCandleBlock.LIT, false), Block.NOTIFY_ALL);
			}
		}

		return SpellCastResult.ok();
	}
}
