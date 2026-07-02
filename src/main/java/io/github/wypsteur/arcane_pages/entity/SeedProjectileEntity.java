package io.github.wypsteur.arcane_pages.entity;

import io.github.wypsteur.arcane_pages.registry.ModEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

public class SeedProjectileEntity extends ThrownItemEntity {
	private static final float DAMAGE = 1.0F;

	public SeedProjectileEntity(EntityType<? extends SeedProjectileEntity> entityType, World world) {
		super(entityType, world);
	}

	public SeedProjectileEntity(World world, LivingEntity owner, ItemStack stack) {
		super(ModEntities.SEED_PROJECTILE, owner, world, stack);
	}

	@Override
	protected Item getDefaultItem() {
		return Items.WHEAT_SEEDS;
	}

	@Override
	protected void onEntityHit(EntityHitResult entityHitResult) {
		super.onEntityHit(entityHitResult);
		if (!(getEntityWorld() instanceof ServerWorld serverWorld)) {
			return;
		}

		Entity target = entityHitResult.getEntity();
		target.damage(serverWorld, getDamageSources().thrown(this, getOwner()), DAMAGE);
	}

	@Override
	protected void onCollision(HitResult hitResult) {
		super.onCollision(hitResult);
		if (!getEntityWorld().isClient()) {
			discard();
		}
	}
}
