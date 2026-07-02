package io.github.wypsteur.arcane_pages.spell.target;

import io.github.wypsteur.arcane_pages.data.SpellDefinition;
import io.github.wypsteur.arcane_pages.util.SafeTeleport;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

public class LookedBlockTargetResolver implements TargetResolver {
	@Override
	public TargetResult resolve(World world, PlayerEntity player, SpellDefinition spell) {
		if (!(world instanceof ServerWorld serverWorld)) {
			return TargetResult.miss();
		}

		HitResult hit = player.raycast(spell.rangeBlocks(), 1.0F, false);
		if (hit.getType() != HitResult.Type.BLOCK || !(hit instanceof BlockHitResult blockHit)) {
			return TargetResult.miss();
		}

		return SafeTeleport.findDestination(serverWorld, player, blockHit.getBlockPos(), blockHit.getSide())
			.map(TargetResult::destination)
			.orElseGet(TargetResult::miss);
	}
}
