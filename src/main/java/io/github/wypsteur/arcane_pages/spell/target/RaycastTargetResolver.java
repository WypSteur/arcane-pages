package io.github.wypsteur.arcane_pages.spell.target;

import io.github.wypsteur.arcane_pages.data.SpellDefinition;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class RaycastTargetResolver implements TargetResolver {
	@Override
	public TargetResult resolve(World world, PlayerEntity player, SpellDefinition spell) {
		Vec3d start = player.getEyePos();
		Vec3d look = player.getRotationVec(1.0F);
		return TargetResult.destination(start.add(look.multiply(spell.rangeBlocks())));
	}
}
