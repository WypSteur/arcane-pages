package io.github.wypsteur.arcane_pages.world;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class TemporaryFroststepManager {
	private static final Map<ServerWorld, Map<UUID, Long>> ACTIVE = new HashMap<>();

	private TemporaryFroststepManager() {
	}

	public static void register() {
		ServerTickEvents.END_WORLD_TICK.register(TemporaryFroststepManager::tick);
	}

	public static void apply(ServerWorld world, LivingEntity entity, int durationTicks) {
		ACTIVE.computeIfAbsent(world, ignored -> new HashMap<>())
			.put(entity.getUuid(), world.getTime() + durationTicks);
		entity.extinguish();
		entity.setFrozenTicks(0);
	}

	public static boolean isActive(Entity entity) {
		if (!(entity.getEntityWorld() instanceof ServerWorld world)) {
			return false;
		}

		Map<UUID, Long> entities = ACTIVE.get(world);
		return entities != null && world.getTime() < entities.getOrDefault(entity.getUuid(), 0L);
	}

	private static void tick(ServerWorld world) {
		Map<UUID, Long> entities = ACTIVE.get(world);
		if (entities == null) {
			return;
		}

		Iterator<Map.Entry<UUID, Long>> iterator = entities.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<UUID, Long> entry = iterator.next();
			if (world.getTime() >= entry.getValue()) {
				iterator.remove();
				continue;
			}

			Entity entity = world.getEntityAnyDimension(entry.getKey());
			if (!(entity instanceof LivingEntity livingEntity) || entity.getEntityWorld() != world) {
				iterator.remove();
				continue;
			}

			livingEntity.extinguish();
			livingEntity.setFrozenTicks(0);
		}

		if (entities.isEmpty()) {
			ACTIVE.remove(world);
		}
	}
}
