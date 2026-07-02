package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

import java.util.Set;

public class SafeTeleportAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		Vec3d destination = context.target().destination().orElse(null);
		if (destination == null) {
			return SpellCastResult.silentFail();
		}

		Vec3d origin = new Vec3d(context.player().getX(), context.player().getY(), context.player().getZ());
		context.world().spawnParticles(ParticleTypes.PORTAL, origin.x, origin.y + 1.0D, origin.z, 24, 0.4D, 0.8D, 0.4D, 0.2D);
		context.player().teleport(context.world(), destination.x, destination.y, destination.z, Set.of(), context.player().getYaw(), context.player().getPitch(), false);
		context.player().setVelocity(0.0D, 0.0D, 0.0D);
		context.world().spawnParticles(ParticleTypes.PORTAL, destination.x, destination.y + 1.0D, destination.z, 32, 0.4D, 0.8D, 0.4D, 0.2D);
		context.world().playSound(null, destination.x, destination.y, destination.z, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.0F, 1.0F);
		return SpellCastResult.ok();
	}
}
