package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.text.Text;

import java.util.Map;

public final class SpellActionPipeline {
	private static final Map<String, SpellAction> ACTIONS = Map.ofEntries(
		Map.entry("apply_nearby_status_effect", new ApplyNearbyStatusEffectAction()),
		Map.entry("apply_status_effect", new ApplyStatusEffectAction()),
		Map.entry("area_damage", new AreaDamageAction()),
		Map.entry("briarwake", new BriarwakeAction()),
		Map.entry("block_interaction", new BlockInteractionAction()),
		Map.entry("deal_freeze_damage", new DealFreezeDamageAction()),
		Map.entry("extinguish_nearby", new ExtinguishNearbyAction()),
		Map.entry("freeze_nearby_ticks", new FreezeNearbyTicksAction()),
		Map.entry("freeze_ticks", new FreezeTicksAction()),
		Map.entry("knockback_entity", new KnockbackEntityAction()),
		Map.entry("lock_movement", new PreventJumpAction()),
		Map.entry("melt_nearby_snow_ice", new MeltNearbySnowIceAction()),
		Map.entry("place_sigil", new PlaceSigilAction()),
		Map.entry("place_temporary_block", new PlaceTemporaryBlockAction()),
		Map.entry("play_sound", new PlaySoundAction()),
		Map.entry("powder_snow_safe_walk", new PowderSnowSafeWalkAction()),
		Map.entry("prevent_jump", new PreventJumpAction()),
		Map.entry("push_nearby_upward", new PushNearbyUpwardAction()),
		Map.entry("raycast_damage", new RaycastDamageAction()),
		Map.entry("reveal_entities", new RevealEntitiesAction()),
		Map.entry("remove_nearby_status_effect", new RemoveNearbyStatusEffectAction()),
		Map.entry("remove_status_effect", new RemoveStatusEffectAction()),
		Map.entry("safe_teleport", new SafeTeleportAction()),
		Map.entry("spawn_particles", new SpawnParticlesAction()),
		Map.entry("spawn_projectile", new SpawnProjectileAction()),
		Map.entry("set_fire_ticks", new SetFireTicksAction()),
		Map.entry("try_growth", new TryGrowthAction()),
		Map.entry("zero_gravity", new ZeroGravityAction())
	);

	private SpellActionPipeline() {
	}

	public static SpellCastResult execute(SpellCastContext context) {
		for (SpellActionSpec spec : context.spell().actions()) {
			SpellAction action = ACTIONS.get(spec.type());
			if (action == null) {
				return SpellCastResult.fail(Text.translatable("text.arcane_pages.spellbook.unknown_action", spec.type()));
			}

			SpellCastResult result = action.execute(context, spec);
			if (!result.success()) {
				return result;
			}
		}

		return SpellCastResult.ok();
	}
}
