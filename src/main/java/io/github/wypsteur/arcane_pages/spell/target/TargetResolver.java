package io.github.wypsteur.arcane_pages.spell.target;

import io.github.wypsteur.arcane_pages.data.SpellDefinition;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

public interface TargetResolver {
	TargetResult resolve(World world, PlayerEntity player, SpellDefinition spell);
}
