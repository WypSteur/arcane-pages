package io.github.wypsteur.arcane_pages.world;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class TemporaryMovementLockManager {
	private static final double MAX_ALLOWED_DRIFT_SQUARED = 0.0001D;
	private static final Map<ServerWorld, Map<UUID, MovementLock>> MOVEMENT_LOCKS = new HashMap<>();

	private TemporaryMovementLockManager() {
	}

	public static void register() {
		ServerTickEvents.END_WORLD_TICK.register(TemporaryMovementLockManager::tick);
	}

	public static void lockMovement(ServerWorld world, Entity entity, int durationTicks) {
		lockMovementAt(world, entity, new Vec3d(entity.getX(), entity.getY(), entity.getZ()), durationTicks);
	}

	public static void lockMovementAt(ServerWorld world, Entity entity, Vec3d anchor, int durationTicks) {
		MOVEMENT_LOCKS.computeIfAbsent(world, ignored -> new HashMap<>())
			.put(entity.getUuid(), new MovementLock(
				anchor,
				entity.getYaw(),
				entity.getPitch(),
				world.getTime() + durationTicks
			));
	}

	private static void tick(ServerWorld world) {
		Map<UUID, MovementLock> locks = MOVEMENT_LOCKS.get(world);
		if (locks == null) {
			return;
		}

		Iterator<Map.Entry<UUID, MovementLock>> iterator = locks.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<UUID, MovementLock> entry = iterator.next();
			MovementLock lock = entry.getValue();
			if (world.getTime() >= lock.expiresAtTick()) {
				iterator.remove();
				continue;
			}

			Entity entity = world.getEntityAnyDimension(entry.getKey());
			if (entity == null || entity.getEntityWorld() != world) {
				iterator.remove();
				continue;
			}

			Vec3d velocity = entity.getVelocity();
			if (velocity.lengthSquared() > 0.0D) {
				entity.setVelocity(0.0D, 0.0D, 0.0D);
			}
			entity.fallDistance = 0.0F;

			Vec3d currentPos = new Vec3d(entity.getX(), entity.getY(), entity.getZ());
			if (currentPos.squaredDistanceTo(lock.anchor()) > MAX_ALLOWED_DRIFT_SQUARED) {
				entity.teleport(world, lock.anchor().x, lock.anchor().y, lock.anchor().z, Set.of(), lock.yaw(), lock.pitch(), false);
			}

			entity.velocityDirty = true;
		}

		if (locks.isEmpty()) {
			MOVEMENT_LOCKS.remove(world);
		}
	}

	private record MovementLock(Vec3d anchor, float yaw, float pitch, long expiresAtTick) {
	}
}
