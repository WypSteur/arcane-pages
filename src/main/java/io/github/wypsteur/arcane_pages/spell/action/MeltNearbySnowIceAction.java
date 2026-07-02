package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;

public class MeltNearbySnowIceAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		int radius = (int) Math.ceil(Math.max(0.0D, context.spell().rangeBlocks()));
		BlockPos center = context.player().getBlockPos();
		for (BlockPos pos : BlockPos.iterate(center.add(-radius, -1, -radius), center.add(radius, radius, radius))) {
			if (pos.getSquaredDistance(center) > radius * radius) {
				continue;
			}

			BlockState state = context.world().getBlockState(pos);
			if (state.isOf(Blocks.SNOW) || state.isOf(Blocks.SNOW_BLOCK)) {
				context.world().removeBlock(pos, false);
			} else if (state.isOf(Blocks.ICE) || state.isOf(Blocks.FROSTED_ICE)) {
				context.world().setBlockState(pos, Blocks.WATER.getDefaultState(), Block.NOTIFY_ALL);
			}
		}

		return SpellCastResult.ok();
	}
}
