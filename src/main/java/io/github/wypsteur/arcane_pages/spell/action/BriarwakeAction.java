package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import io.github.wypsteur.arcane_pages.world.TemporaryBriarwakeManager;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

public class BriarwakeAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		TemporaryBriarwakeManager.start(context.world(), context.player(), spec.durationTicks());
		context.world().spawnParticles(ParticleTypes.SPORE_BLOSSOM_AIR, context.player().getX(), context.player().getY() + 0.25D, context.player().getZ(), 18, 0.7D, 0.1D, 0.7D, 0.0D);
		context.world().playSound(null, context.player().getX(), context.player().getY(), context.player().getZ(), SoundEvents.BLOCK_ROOTS_PLACE, SoundCategory.PLAYERS, 0.9F, 0.8F);
		return SpellCastResult.ok();
	}
}
