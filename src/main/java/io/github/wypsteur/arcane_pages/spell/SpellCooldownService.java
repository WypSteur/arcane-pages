package io.github.wypsteur.arcane_pages.spell;

import io.github.wypsteur.arcane_pages.data.SpellDefinition;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.UseCooldownComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class SpellCooldownService {
	private static final Map<UUID, Map<Identifier, Long>> COOLDOWNS = new HashMap<>();

	private SpellCooldownService() {
	}

	public static boolean isOnCooldown(ServerWorld world, PlayerEntity player, Identifier group) {
		long readyAt = COOLDOWNS.getOrDefault(player.getUuid(), Map.of()).getOrDefault(group, 0L);
		return world.getTime() < readyAt;
	}

	public static void prepareStack(ItemStack stack, SpellDefinition spell) {
		stack.set(
			DataComponentTypes.USE_COOLDOWN,
			new UseCooldownComponent(spell.cooldownTicks() / 20.0F, Optional.of(spell.cooldownGroup()))
		);
	}

	public static void apply(ServerWorld world, PlayerEntity player, ItemStack stack, Identifier group, int ticks) {
		COOLDOWNS.computeIfAbsent(player.getUuid(), uuid -> new HashMap<>()).put(group, world.getTime() + ticks);
		player.getItemCooldownManager().set(stack, ticks);
	}
}
