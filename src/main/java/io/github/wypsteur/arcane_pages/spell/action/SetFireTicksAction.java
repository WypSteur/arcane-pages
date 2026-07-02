package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;

public class SetFireTicksAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		Entity target = context.target().entity().orElse(null);
		if (target == null) {
			return SpellCastResult.ok();
		}

		target.setOnFireForTicks(spec.durationTicks());
		return SpellCastResult.ok();
	}
}
