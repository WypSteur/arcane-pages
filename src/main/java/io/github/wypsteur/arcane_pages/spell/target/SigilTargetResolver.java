package io.github.wypsteur.arcane_pages.spell.target;

import io.github.wypsteur.arcane_pages.data.SpellDefinition;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

public class SigilTargetResolver implements TargetResolver {
	@Override
	public TargetResult resolve(World world, PlayerEntity player, SpellDefinition spell) {
		HitResult hit = player.raycast(spell.rangeBlocks(), 1.0F, false);
		if (hit.getType() != HitResult.Type.BLOCK || !(hit instanceof BlockHitResult blockHit)) {
			return TargetResult.miss();
		}

		return TargetResult.block(blockHit.getBlockPos(), blockHit.getSide());
	}
}
