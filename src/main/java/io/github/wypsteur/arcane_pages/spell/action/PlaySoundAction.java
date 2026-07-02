package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

public class PlaySoundAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		context.world().playSound(null, context.player().getX(), context.player().getY(), context.player().getZ(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 1.0F, 1.0F);
		return SpellCastResult.ok();
	}
}
