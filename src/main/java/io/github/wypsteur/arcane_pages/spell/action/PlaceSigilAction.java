package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import io.github.wypsteur.arcane_pages.world.TemporarySigilManager;
import net.minecraft.util.math.BlockPos;

public class PlaceSigilAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		BlockPos basePos = context.target().blockPos().orElse(null);
		if (basePos == null) {
			return SpellCastResult.silentFail();
		}

		BlockPos sigilPos = basePos.offset(context.target().blockSide().orElse(net.minecraft.util.math.Direction.UP));
		if (!context.world().getBlockState(sigilPos).isReplaceable()) {
			return SpellCastResult.silentFail();
		}

		int lifetimeTicks = Math.max(20, spec.durationTicks());
		int maxTriggers = Math.max(1, spec.amplifier());
		double radius = spec.value() > 0.0F ? spec.value() : Math.max(1.0D, context.spell().rangeBlocks() / 3.0D);
		return TemporarySigilManager.place(context.world(), context.player(), sigilPos, context.spell().id(), spec.effectId(), lifetimeTicks, maxTriggers, radius)
			? SpellCastResult.ok()
			: SpellCastResult.silentFail();
	}
}
