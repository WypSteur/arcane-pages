package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;

public class ApplyNearbyStatusEffectAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		RegistryEntry.Reference<StatusEffect> effect = Registries.STATUS_EFFECT.getEntry(spec.effectId())
			.orElse(null);
		if (effect == null) {
			return SpellCastResult.fail(Text.translatable("text.arcane_pages.spellbook.unknown_effect"));
		}

		boolean includeCaster = "caster_and_nearby".equals(spec.target());
		boolean hostilesOnly = spec.target().contains("hostile");
		for (LivingEntity entity : NearbyLivingEntityCollector.collect(context, includeCaster, hostilesOnly)) {
			entity.addStatusEffect(new StatusEffectInstance(effect, spec.durationTicks(), spec.amplifier(), false, false, true), context.player());
		}

		return SpellCastResult.ok();
	}
}
