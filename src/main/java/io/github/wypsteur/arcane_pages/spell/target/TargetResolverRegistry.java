package io.github.wypsteur.arcane_pages.spell.target;

import io.github.wypsteur.arcane_pages.data.SpellDefinition;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

import java.util.Map;

public final class TargetResolverRegistry {
	private static final Map<String, TargetResolver> RESOLVERS = Map.of(
		"aura", new AuraTargetResolver(),
		"looked_block", new LookedBlockTargetResolver(),
		"looked_entity", new LookedEntityTargetResolver(),
		"raycast", new RaycastTargetResolver(),
		"sigil", new SigilTargetResolver(),
		"self", new SelfTargetResolver(),
		"touch", new TouchTargetResolver()
	);

	private TargetResolverRegistry() {
	}

	public static TargetResult resolve(String type, World world, PlayerEntity player, SpellDefinition spell) {
		TargetResolver resolver = RESOLVERS.get(type);
		if (resolver == null) {
			return TargetResult.miss();
		}

		return resolver.resolve(world, player, spell);
	}
}
