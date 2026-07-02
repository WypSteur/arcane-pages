package io.github.wypsteur.arcane_pages.world;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class TemporaryBriarwakeManager {
	private static final int PATCH_INTERVAL_TICKS = 5;
	private static final double PATCH_RADIUS = 1.4D;
	private static final Map<ServerWorld, Map<UUID, BriarwakeTrail>> TRAILS = new HashMap<>();

	private TemporaryBriarwakeManager() {
	}

	public static void register() {
		ServerTickEvents.END_WORLD_TICK.register(TemporaryBriarwakeManager::tick);
	}

	public static void start(ServerWorld world, PlayerEntity player, int durationTicks) {
		TRAILS.computeIfAbsent(world, ignored -> new HashMap<>())
			.put(player.getUuid(), new BriarwakeTrail(world.getTime() + durationTicks, 0L, new ArrayList<>()));
	}

	private static void tick(ServerWorld world) {
		Map<UUID, BriarwakeTrail> trails = TRAILS.get(world);
		if (trails == null) {
			return;
		}

		Iterator<Map.Entry<UUID, BriarwakeTrail>> iterator = trails.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<UUID, BriarwakeTrail> entry = iterator.next();
			BriarwakeTrail trail = entry.getValue();
			PlayerEntity player = world.getPlayerByUuid(entry.getKey());
			if (player == null || world.getTime() >= trail.expiresAtTick()) {
				iterator.remove();
				continue;
			}

			if (world.getTime() >= trail.nextPatchTick()) {
				trail.patches().add(new BriarPatch(new Vec3d(player.getX(), player.getY(), player.getZ()), world.getTime() + 100L));
				trail.nextPatchTick = world.getTime() + PATCH_INTERVAL_TICKS;
			}

			Iterator<BriarPatch> patchIterator = trail.patches().iterator();
			while (patchIterator.hasNext()) {
				BriarPatch patch = patchIterator.next();
				if (world.getTime() >= patch.expiresAtTick()) {
					patchIterator.remove();
					continue;
				}

				world.spawnParticles(ParticleTypes.SPORE_BLOSSOM_AIR, patch.pos().x, patch.pos().y + 0.15D, patch.pos().z, 1, 0.45D, 0.05D, 0.45D, 0.0D);
				Box box = Box.of(patch.pos().add(0.0D, 0.6D, 0.0D), PATCH_RADIUS * 2.0D, 1.2D, PATCH_RADIUS * 2.0D);
				for (LivingEntity entity : world.getEntitiesByClass(LivingEntity.class, box, entity -> entity instanceof HostileEntity && entity.isAlive())) {
					entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 30, 0, false, false, true), player);
				}
			}
		}

		if (trails.isEmpty()) {
			TRAILS.remove(world);
		}
	}

	private record BriarPatch(Vec3d pos, long expiresAtTick) {
	}

	private static final class BriarwakeTrail {
		private final long expiresAtTick;
		private final List<BriarPatch> patches;
		private long nextPatchTick;

		private BriarwakeTrail(long expiresAtTick, long nextPatchTick, List<BriarPatch> patches) {
			this.expiresAtTick = expiresAtTick;
			this.nextPatchTick = nextPatchTick;
			this.patches = patches;
		}

		private long expiresAtTick() {
			return this.expiresAtTick;
		}

		private long nextPatchTick() {
			return this.nextPatchTick;
		}

		private List<BriarPatch> patches() {
			return this.patches;
		}
	}
}
