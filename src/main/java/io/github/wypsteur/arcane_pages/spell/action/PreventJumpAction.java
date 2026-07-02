package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import io.github.wypsteur.arcane_pages.world.TemporaryMovementLockManager;
import net.minecraft.entity.Entity;

public class PreventJumpAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		Entity target = context.target().entity().orElse(null);
		if (target != null) {
			TemporaryMovementLockManager.lockMovement(context.world(), target, spec.durationTicks());
		}

		return SpellCastResult.ok();
	}
}
