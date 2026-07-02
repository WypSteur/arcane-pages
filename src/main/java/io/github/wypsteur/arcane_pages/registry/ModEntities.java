package io.github.wypsteur.arcane_pages.registry;

import io.github.wypsteur.arcane_pages.ArcanePagesMod;
import io.github.wypsteur.arcane_pages.entity.SeedProjectileEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

public final class ModEntities {
	public static final EntityType<SeedProjectileEntity> SEED_PROJECTILE = registerSeedProjectile();

	private ModEntities() {
	}

	public static void register() {
		ArcanePagesMod.LOGGER.debug("Registered Arcane Pages entities.");
	}

	private static EntityType<SeedProjectileEntity> registerSeedProjectile() {
		RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, ArcanePagesMod.id("seed_projectile"));
		EntityType<SeedProjectileEntity> entityType = FabricEntityTypeBuilder
			.<SeedProjectileEntity>create(SpawnGroup.MISC, (type, world) -> new SeedProjectileEntity(type, world))
			.dimensions(EntityDimensions.fixed(0.25F, 0.25F))
			.trackable(4, 10, true)
			.build(key);
		return Registry.register(Registries.ENTITY_TYPE, key, entityType);
	}
}
