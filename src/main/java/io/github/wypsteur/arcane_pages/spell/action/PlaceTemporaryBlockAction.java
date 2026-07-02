package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import io.github.wypsteur.arcane_pages.world.TemporaryBlockManager;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;

public class PlaceTemporaryBlockAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		Entity target = context.target().entity().orElse(null);
		if (target == null) {
			return SpellCastResult.ok();
		}

		BlockPos pos = target.getBlockPos();
		BlockState leaves = Blocks.OAK_LEAVES.getDefaultState()
			.with(LeavesBlock.PERSISTENT, true)
			.with(LeavesBlock.DISTANCE, LeavesBlock.MAX_DISTANCE);
		TemporaryBlockManager.place(context.world(), pos, leaves, spec.durationTicks());
		TemporaryBlockManager.place(context.world(), pos.up(), leaves, spec.durationTicks());
		return SpellCastResult.ok();
	}
}
