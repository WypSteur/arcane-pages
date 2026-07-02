package io.github.wypsteur.arcane_pages.spell.target;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.Optional;

public record TargetResult(Optional<Entity> entity, Optional<BlockPos> blockPos, Optional<Direction> blockSide, Optional<Vec3d> destination) {
	public static TargetResult entity(Entity entity) {
		return new TargetResult(Optional.of(entity), Optional.empty(), Optional.empty(), Optional.empty());
	}

	public static TargetResult block(BlockPos pos, Direction side) {
		return new TargetResult(Optional.empty(), Optional.of(pos), Optional.of(side), Optional.empty());
	}

	public static TargetResult destination(Vec3d destination) {
		return new TargetResult(Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(destination));
	}

	public static TargetResult miss() {
		return new TargetResult(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
	}

	public boolean hasEntity() {
		return entity.isPresent();
	}

	public boolean hasBlock() {
		return blockPos.isPresent();
	}

	public boolean hasTarget() {
		return hasEntity() || hasBlock() || destination.isPresent();
	}
}
