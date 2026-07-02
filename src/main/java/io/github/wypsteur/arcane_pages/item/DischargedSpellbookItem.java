package io.github.wypsteur.arcane_pages.item;

import io.github.wypsteur.arcane_pages.data.SpellbookData;
import io.github.wypsteur.arcane_pages.registry.ModComponents;
import io.github.wypsteur.arcane_pages.spell.SpellRegistry;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.function.Consumer;

public class DischargedSpellbookItem extends Item {
	public DischargedSpellbookItem(Settings settings) {
		super(settings);
	}

	@Override
	public Text getName(ItemStack stack) {
		SpellbookData data = stack.get(ModComponents.SPELLBOOK_DATA);
		if (data == null) {
			return super.getName(stack);
		}

		return SpellRegistry.get(data.spellId())
			.<Text>map(spell -> Text.translatable("item.arcane_pages.discharged_spellbook.named", spell.spellName()))
			.orElseGet(() -> super.getName(stack));
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> tooltip, TooltipType type) {
		SpellbookData data = stack.get(ModComponents.SPELLBOOK_DATA);
		if (data != null) {
			tooltip.accept(Text.translatable("item.arcane_pages.spellbook.discharged").formatted(Formatting.GRAY));
			tooltip.accept(Text.translatable("item.arcane_pages.spellbook.charge", data.currentCharge(), data.maxCharge()).formatted(Formatting.DARK_GRAY));
		}
	}
}
