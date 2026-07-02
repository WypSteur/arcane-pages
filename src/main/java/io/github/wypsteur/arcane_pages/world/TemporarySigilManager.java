package io.github.wypsteur.arcane_pages.world;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.block.LightBlock;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class TemporarySigilManager {
	private static final Map<ServerWorld, Map<BlockPos, TemporarySigil>> SIGILS = new HashMap<>();

	private TemporarySigilManager() {
	}

	public static void register() {
		ServerTickEvents.END_WORLD_TICK.register(TemporarySigilManager::tick);
	}

	public static boolean place(ServerWorld world, PlayerEntity caster, BlockPos pos, Identifier spellId, Identifier effectId, int lifetimeTicks, int maxTriggers, double radius) {
		SigilKind kind = SigilKind.from(effectId);
		BlockPos immutablePos = pos.toImmutable();
		if (kind == SigilKind.LIGHT && world.getBlockState(immutablePos).isReplaceable()) {
			TemporaryBlockManager.place(world, immutablePos, Blocks.LIGHT.getDefaultState().with(LightBlock.LEVEL_15, 12), lifetimeTicks);
		}

		SIGILS.computeIfAbsent(world, ignored -> new HashMap<>())
			.put(immutablePos, new TemporarySigil(caster.getUuid(), spellId, kind, world.getTime() + lifetimeTicks, maxTriggers, Math.max(0.5D, radius), 0L));
		world.playSound(null, immutablePos, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.BLOCKS, 0.8F, 1.25F);
		return true;
	}

	private static void tick(ServerWorld world) {
		Map<BlockPos, TemporarySigil> sigils = SIGILS.get(world);
		if (sigils == null) {
			return;
		}

		Iterator<Map.Entry<BlockPos, TemporarySigil>> iterator = sigils.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<BlockPos, TemporarySigil> entry = iterator.next();
			BlockPos pos = entry.getKey();
			TemporarySigil sigil = entry.getValue();
			if (world.getTime() >= sigil.expiresAtTick()) {
				iterator.remove();
				continue;
			}

			spawnIdleParticles(world, pos, sigil);
			if (world.getTime() < sigil.nextTriggerTick()) {
				continue;
			}

			LivingEntity trigger = findTrigger(world, pos, sigil);
			if (trigger == null) {
				continue;
			}

			trigger(world, pos, sigil, trigger);
			sigil.triggersRemaining--;
			sigil.nextTriggerTick = world.getTime() + 20L;
			if (sigil.triggersRemaining <= 0) {
				iterator.remove();
			}
		}

		if (sigils.isEmpty()) {
			SIGILS.remove(world);
		}
	}

	private static LivingEntity findTrigger(ServerWorld world, BlockPos pos, TemporarySigil sigil) {
		Vec3d center = Vec3d.ofCenter(pos);
		Box box = Box.of(center, sigil.radius() * 2.0D, 1.5D, sigil.radius() * 2.0D);
		for (LivingEntity entity : world.getEntitiesByClass(LivingEntity.class, box, entity -> entity.isAlive() && !entity.isSpectator())) {
			if (!canTrigger(sigil, entity)) {
				continue;
			}

			if (entityPos(entity).squaredDistanceTo(center) <= sigil.radius() * sigil.radius()) {
				return entity;
			}
		}

		return null;
	}

	private static boolean canTrigger(TemporarySigil sigil, LivingEntity entity) {
		return switch (sigil.kind()) {
			case FIRE, FROST, GROWTH, ENDER -> entity instanceof HostileEntity && !entity.getUuid().equals(sigil.ownerUuid());
			case CLEANSE -> entity instanceof PlayerEntity;
			case ECHO, LIGHT -> !entity.getUuid().equals(sigil.ownerUuid());
		};
	}

	private static void trigger(ServerWorld world, BlockPos pos, TemporarySigil sigil, LivingEntity trigger) {
		Vec3d center = Vec3d.ofCenter(pos);
		switch (sigil.kind()) {
			case FIRE -> {
				trigger.damage(world, world.getDamageSources().inFire(), 3.0F);
				trigger.setOnFireForTicks(80);
				world.spawnParticles(ParticleTypes.FLAME, center.x, center.y, center.z, 24, 0.8D, 0.2D, 0.8D, 0.02D);
				world.playSound(null, pos, SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.BLOCKS, 0.9F, 1.0F);
			}
			case FROST -> {
				addStatusEffect(trigger, Identifier.ofVanilla("slowness"), 100, 2);
				trigger.setFrozenTicks(Math.max(trigger.getFrozenTicks(), 100));
				world.spawnParticles(ParticleTypes.SNOWFLAKE, center.x, center.y, center.z, 24, 0.8D, 0.2D, 0.8D, 0.02D);
				world.playSound(null, pos, SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.BLOCKS, 0.6F, 1.4F);
			}
			case GROWTH -> {
				addStatusEffect(trigger, Identifier.ofVanilla("slowness"), 100, 2);
				TemporaryMovementLockManager.lockMovement(world, trigger, 35);
				world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, center.x, center.y, center.z, 18, 0.8D, 0.2D, 0.8D, 0.02D);
				world.playSound(null, pos, SoundEvents.BLOCK_GRASS_BREAK, SoundCategory.BLOCKS, 0.8F, 0.7F);
			}
			case LIGHT -> {
				for (LivingEntity entity : collectNearby(world, center, sigil.radius(), false)) {
					addStatusEffect(entity, Identifier.ofVanilla("glowing"), 100, 0);
				}
				world.spawnParticles(ParticleTypes.END_ROD, center.x, center.y, center.z, 18, 0.8D, 0.2D, 0.8D, 0.02D);
			}
			case ENDER -> {
				Vec3d velocity = trigger.getVelocity().multiply(-0.8D).add(0.0D, 0.2D, 0.0D);
				trigger.setVelocity(velocity);
				trigger.velocityDirty = true;
				world.spawnParticles(ParticleTypes.PORTAL, center.x, center.y, center.z, 32, 0.8D, 0.3D, 0.8D, 0.1D);
				world.playSound(null, pos, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.BLOCKS, 0.7F, 1.2F);
			}
			case ECHO -> {
				for (LivingEntity entity : collectNearby(world, center, Math.max(5.0D, sigil.radius()), false)) {
					addStatusEffect(entity, Identifier.ofVanilla("glowing"), 60, 0);
				}
				world.spawnParticles(ParticleTypes.SCULK_SOUL, center.x, center.y, center.z, 18, 0.8D, 0.2D, 0.8D, 0.02D);
				world.playSound(null, pos, SoundEvents.BLOCK_SCULK_SENSOR_CLICKING, SoundCategory.BLOCKS, 0.8F, 1.0F);
			}
			case CLEANSE -> {
				removeOneHarmfulEffect(trigger);
				trigger.extinguish();
				world.spawnParticles(ParticleTypes.WITCH, center.x, center.y, center.z, 18, 0.8D, 0.2D, 0.8D, 0.02D);
				world.playSound(null, pos, SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.BLOCKS, 0.6F, 1.3F);
			}
		}
	}

	private static Iterable<LivingEntity> collectNearby(ServerWorld world, Vec3d center, double radius, boolean hostilesOnly) {
		Box box = Box.of(center, radius * 2.0D, radius * 2.0D, radius * 2.0D);
		ArrayList<LivingEntity> entities = new ArrayList<>();
		for (LivingEntity entity : world.getEntitiesByClass(LivingEntity.class, box, entity -> entity.isAlive() && !entity.isSpectator())) {
			if ((!hostilesOnly || entity instanceof HostileEntity) && entityPos(entity).squaredDistanceTo(center) <= radius * radius) {
				entities.add(entity);
			}
		}

		return entities;
	}

	private static void addStatusEffect(LivingEntity entity, Identifier effectId, int durationTicks, int amplifier) {
		Registries.STATUS_EFFECT.getEntry(effectId)
			.ifPresent(effect -> entity.addStatusEffect(new StatusEffectInstance(effect, durationTicks, amplifier, false, false, true)));
	}

	private static void removeOneHarmfulEffect(LivingEntity entity) {
		for (RegistryEntry<StatusEffect> effect : new ArrayList<>(entity.getActiveStatusEffects().keySet())) {
			if (effect.value().getCategory() == StatusEffectCategory.HARMFUL) {
				entity.removeStatusEffect(effect);
				return;
			}
		}
	}

	private static void spawnIdleParticles(ServerWorld world, BlockPos pos, TemporarySigil sigil) {
		if (world.getTime() % 10L != 0L) {
			return;
		}

		Vec3d center = Vec3d.ofCenter(pos).add(0.0D, 0.05D, 0.0D);
		ParticleEffect particle = switch (sigil.kind()) {
			case FIRE -> ParticleTypes.SMALL_FLAME;
			case FROST -> ParticleTypes.SNOWFLAKE;
			case GROWTH -> ParticleTypes.HAPPY_VILLAGER;
			case LIGHT -> ParticleTypes.END_ROD;
			case ENDER -> ParticleTypes.PORTAL;
			case ECHO -> ParticleTypes.SCULK_SOUL;
			case CLEANSE -> ParticleTypes.WITCH;
		};
		world.spawnParticles(particle, center.x, center.y, center.z, 4, 0.45D, 0.02D, 0.45D, 0.0D);
	}

	private static Vec3d entityPos(LivingEntity entity) {
		return new Vec3d(entity.getX(), entity.getY(), entity.getZ());
	}

	private enum SigilKind {
		FIRE,
		FROST,
		GROWTH,
		LIGHT,
		ENDER,
		ECHO,
		CLEANSE;

		private static SigilKind from(Identifier id) {
			return switch (id.getPath()) {
				case "fire" -> FIRE;
				case "frost" -> FROST;
				case "growth" -> GROWTH;
				case "light" -> LIGHT;
				case "ender" -> ENDER;
				case "echo" -> ECHO;
				case "cleanse" -> CLEANSE;
				default -> FIRE;
			};
		}
	}

	private static final class TemporarySigil {
		private final UUID ownerUuid;
		private final Identifier spellId;
		private final SigilKind kind;
		private final long expiresAtTick;
		private final double radius;
		private int triggersRemaining;
		private long nextTriggerTick;

		private TemporarySigil(UUID ownerUuid, Identifier spellId, SigilKind kind, long expiresAtTick, int triggersRemaining, double radius, long nextTriggerTick) {
			this.ownerUuid = ownerUuid;
			this.spellId = spellId;
			this.kind = kind;
			this.expiresAtTick = expiresAtTick;
			this.triggersRemaining = Math.max(1, triggersRemaining);
			this.radius = radius;
			this.nextTriggerTick = nextTriggerTick;
		}

		private UUID ownerUuid() {
			return ownerUuid;
		}

		private Identifier spellId() {
			return spellId;
		}

		private SigilKind kind() {
			return kind;
		}

		private long expiresAtTick() {
			return expiresAtTick;
		}

		private double radius() {
			return radius;
		}

		private long nextTriggerTick() {
			return nextTriggerTick;
		}
	}
}
