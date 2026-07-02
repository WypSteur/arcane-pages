package io.github.wypsteur.arcane_pages.enchanting;

import io.github.wypsteur.arcane_pages.data.SpellbookData;
import io.github.wypsteur.arcane_pages.registry.ModComponents;
import io.github.wypsteur.arcane_pages.registry.ModItems;
import io.github.wypsteur.arcane_pages.spell.SpellRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class SpellbookRechargeService {
	private SpellbookRechargeService() {
	}

	public static boolean isRechargeable(ItemStack stack) {
		SpellbookData data = stack.get(ModComponents.SPELLBOOK_DATA);
		return stack.isOf(ModItems.DISCHARGED_SPELLBOOK) && data != null && data.discharged();
	}

	public static boolean isArcanePaperInput(ItemStack stack) {
		return stack.isOf(Items.PAPER);
	}

	public static ItemStack createRechargedStack(ItemStack stack) {
		SpellbookData data = stack.get(ModComponents.SPELLBOOK_DATA);
		if (data == null) {
			return ItemStack.EMPTY;
		}

		return SpellRegistry.get(data.spellId())
			.map(spell -> {
				ItemStack charged = ModItems.createSpellbookStack(spell);
				charged.set(ModComponents.SPELLBOOK_DATA, new SpellbookData(
					data.spellId(),
					data.maxCharge(),
					data.maxCharge(),
					false,
					data.modifierId()
				));
				return charged;
			})
			.orElse(ItemStack.EMPTY);
	}

	public static ItemStack createArcanePaperStack() {
		return new ItemStack(ModItems.ARCANE_PAPER);
	}
}
