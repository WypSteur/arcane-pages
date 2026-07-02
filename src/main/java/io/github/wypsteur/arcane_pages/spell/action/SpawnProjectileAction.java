package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.entity.SeedProjectileEntity;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;

public class SpawnProjectileAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		Vec3d direction = context.player().getRotationVec(1.0F).normalize();
		if ("wheat_seeds".equals(spec.effectId().getPath())) {
			SeedProjectileEntity seed = new SeedProjectileEntity(context.world(), context.player(), new ItemStack(Items.WHEAT_SEEDS));
			seed.setVelocity(context.player(), context.player().getPitch(), context.player().getYaw(), 0.0F, 2.4F, 0.4F);
			Vec3d spawnPos = context.player().getEyePos().add(direction.multiply(0.6D));
			seed.refreshPositionAndAngles(spawnPos.x, spawnPos.y, spawnPos.z, context.player().getYaw(), context.player().getPitch());
			context.world().spawnEntity(seed);
			return SpellCastResult.ok();
		}

		FireballEntity fireball = new FireballEntity(context.world(), context.player(), direction, Math.max(0, spec.amplifier()));
		Vec3d spawnPos = context.player().getEyePos().add(direction.multiply(1.2D));
		fireball.refreshPositionAndAngles(spawnPos.x, spawnPos.y, spawnPos.z, context.player().getYaw(), context.player().getPitch());
		context.world().spawnEntity(fireball);
		return SpellCastResult.ok();
	}
}
