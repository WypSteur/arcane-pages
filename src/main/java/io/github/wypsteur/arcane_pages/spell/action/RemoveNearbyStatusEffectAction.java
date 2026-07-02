package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.entry.RegistryEntry;

import java.util.ArrayList;

public class RemoveNearbyStatusEffectAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		boolean includeCaster = "caster_and_nearby".equals(spec.target());
		for (LivingEntity entity : NearbyLivingEntityCollector.collect(context, includeCaster)) {
			removeOneHarmfulEffect(entity);
		}

		return SpellCastResult.ok();
	}

	private void removeOneHarmfulEffect(LivingEntity entity) {
		for (RegistryEntry<StatusEffect> effect : new ArrayList<>(entity.getActiveStatusEffects().keySet())) {
			if (effect.value().getCategory() == StatusEffectCategory.HARMFUL) {
				entity.removeStatusEffect(effect);
				return;
			}
		}
	}
}
