package io.github.wypsteur.arcane_pages.spell.target;

import io.github.wypsteur.arcane_pages.data.SpellDefinition;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class TouchTargetResolver implements TargetResolver {
	@Override
	public TargetResult resolve(World world, PlayerEntity player, SpellDefinition spell) {
		Vec3d start = player.getEyePos();
		Vec3d look = player.getRotationVec(1.0F);
		Vec3d end = start.add(look.multiply(spell.rangeBlocks()));
		double maxDistanceSquared = spell.rangeBlocks() * spell.rangeBlocks();

		HitResult blockHit = player.raycast(spell.rangeBlocks(), 1.0F, false);
		if (blockHit.getType() != HitResult.Type.MISS) {
			maxDistanceSquared = Math.min(maxDistanceSquared, blockHit.getPos().squaredDistanceTo(start));
		}

		Entity closestEntity = null;
		double closestDistanceSquared = maxDistanceSquared;
		Box searchBox = player.getBoundingBox().stretch(look.multiply(spell.rangeBlocks())).expand(1.0D);

		for (Entity entity : world.getOtherEntities(player, searchBox, entity -> !entity.isSpectator() && entity.canHit() && entity.isAlive())) {
			Box entityBox = entity.getBoundingBox().expand(entity.getTargetingMargin());
			Vec3d hitPos = entityBox.raycast(start, end).orElse(null);
			if (hitPos == null) {
				continue;
			}

			double distanceSquared = start.squaredDistanceTo(hitPos);
			if (distanceSquared <= closestDistanceSquared) {
				closestEntity = entity;
				closestDistanceSquared = distanceSquared;
			}
		}

		return closestEntity == null ? TargetResult.miss() : TargetResult.entity(closestEntity);
	}
}
