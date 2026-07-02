package io.github.wypsteur.arcane_pages.spell;

import io.github.wypsteur.arcane_pages.data.SpellDefinition;
import io.github.wypsteur.arcane_pages.spell.target.TargetResult;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;

public record SpellCastContext(
	ServerWorld world,
	PlayerEntity player,
	Hand hand,
	ItemStack stack,
	SpellDefinition spell,
	TargetResult target
) {
}
