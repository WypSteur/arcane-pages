package io.github.wypsteur.arcane_pages.util;

import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.Optional;

public final class SafeTeleport {
	private SafeTeleport() {
	}

	public static Optional<Vec3d> findDestination(ServerWorld world, Entity entity, BlockPos targetBlock, Direction hitSide) {
		BlockPos firstCandidate = hitSide == Direction.DOWN ? targetBlock.up() : targetBlock.offset(hitSide);
		for (BlockPos candidate : candidates(firstCandidate, targetBlock)) {
			Optional<Vec3d> destination = destinationIfSafe(world, entity, candidate);
			if (destination.isPresent()) {
				return destination;
			}
		}

		return Optional.empty();
	}

	private static BlockPos[] candidates(BlockPos firstCandidate, BlockPos targetBlock) {
		return new BlockPos[] {
			firstCandidate,
			targetBlock.up(),
			targetBlock.north(),
			targetBlock.south(),
			targetBlock.east(),
			targetBlock.west()
		};
	}

	private static Optional<Vec3d> destinationIfSafe(ServerWorld world, Entity entity, BlockPos feetPos) {
		if (!world.getBlockState(feetPos).isReplaceable() || !world.getBlockState(feetPos.up()).isReplaceable()) {
			return Optional.empty();
		}

		Vec3d destination = Vec3d.ofBottomCenter(feetPos);
		Box destinationBox = Box.of(destination.add(0.0D, entity.getHeight() / 2.0D, 0.0D), entity.getWidth(), entity.getHeight(), entity.getWidth());
		if (!world.isSpaceEmpty(entity, destinationBox)) {
			return Optional.empty();
		}

		return Optional.of(destination);
	}
}
