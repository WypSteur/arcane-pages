package io.github.wypsteur.arcane_pages.spell;

import io.github.wypsteur.arcane_pages.data.SpellDefinition;
import io.github.wypsteur.arcane_pages.data.SpellbookData;
import io.github.wypsteur.arcane_pages.registry.ModComponents;
import io.github.wypsteur.arcane_pages.registry.ModItems;
import net.minecraft.item.ItemStack;

public final class SpellChargeService {
	private SpellChargeService() {
	}

	public static boolean canSpend(SpellbookData data, int cost) {
		return !data.discharged() && data.currentCharge() > 0 && cost > 0;
	}

	public static ItemStack spend(ItemStack stack, SpellDefinition spell) {
		SpellbookData data = stack.get(ModComponents.SPELLBOOK_DATA);
		if (data == null) {
			data = spell.createInitialSpellbookData();
		}

		int nextCharge = Math.max(0, data.currentCharge() - spell.chargeCost());
		SpellbookData nextData = new SpellbookData(
			data.spellId(),
			nextCharge,
			data.maxCharge(),
			nextCharge <= 0,
			data.modifierId()
		);

		if (nextData.discharged()) {
			ItemStack dischargedStack = new ItemStack(ModItems.DISCHARGED_SPELLBOOK);
			dischargedStack.set(ModComponents.SPELLBOOK_DATA, nextData);
			dischargedStack.set(net.minecraft.component.DataComponentTypes.ITEM_MODEL, io.github.wypsteur.arcane_pages.ArcanePagesMod.id("discharged_spellbook"));
			return dischargedStack;
		}

		stack.set(ModComponents.SPELLBOOK_DATA, nextData);
		return stack;
	}
}
