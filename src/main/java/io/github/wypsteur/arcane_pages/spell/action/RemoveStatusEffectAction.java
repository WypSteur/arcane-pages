package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;

import java.util.ArrayList;

public class RemoveStatusEffectAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		LivingEntity target = resolveTarget(context, spec);
		if (target == null) {
			return SpellCastResult.fail(Text.translatable("text.arcane_pages.spellbook.no_living_target"));
		}

		for (RegistryEntry<StatusEffect> effect : new ArrayList<>(target.getActiveStatusEffects().keySet())) {
			if (effect.value().getCategory() == StatusEffectCategory.HARMFUL) {
				target.removeStatusEffect(effect);
				return SpellCastResult.ok();
			}
		}

		return SpellCastResult.fail(Text.translatable("text.arcane_pages.spellbook.no_negative_effect"));
	}

	private LivingEntity resolveTarget(SpellCastContext context, SpellActionSpec spec) {
		if ("caster".equals(spec.target())) {
			return context.player();
		}

		if (context.target().entity().orElse(null) instanceof LivingEntity livingEntity) {
			return livingEntity;
		}

		return null;
	}
}
