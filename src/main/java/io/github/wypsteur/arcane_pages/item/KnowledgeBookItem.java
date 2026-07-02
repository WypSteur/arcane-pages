package io.github.wypsteur.arcane_pages.item;

import io.github.wypsteur.arcane_pages.data.KnowledgeUnlockData;
import io.github.wypsteur.arcane_pages.knowledge.SpellKnowledgeService;
import io.github.wypsteur.arcane_pages.registry.ModComponents;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import java.util.Optional;
import java.util.function.Consumer;

public class KnowledgeBookItem extends Item {
	public KnowledgeBookItem(Settings settings) {
		super(settings);
	}

	@Override
	public ActionResult use(World world, PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);
		Optional<Identifier> unlock = resolveUnlock(stack);
		if (unlock.isEmpty()) {
			return ActionResult.FAIL;
		}

		if (world.isClient()) {
			return ActionResult.SUCCESS;
		}

		Identifier recipeId = unlock.get();
		if (!SpellKnowledgeService.unlock(player, recipeId)) {
			player.sendMessage(Text.translatable("text.arcane_pages.knowledge.already_unlocked"), true);
			return ActionResult.FAIL;
		}

		if (!player.isCreative()) {
			stack.decrement(1);
		}

		world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.PLAYERS, 0.9F, 1.15F);
		player.sendMessage(Text.translatable("text.arcane_pages.knowledge.unlocked", unlockName(recipeId)), true);
		return ActionResult.SUCCESS_SERVER;
	}

	@Override
	public Text getName(ItemStack stack) {
		Optional<Identifier> unlock = resolveUnlock(stack);
		if (unlock.isEmpty()) {
			return super.getName(stack);
		}

		return Text.translatable("item.arcane_pages.knowledge_book.named", unlockName(unlock.get()));
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> tooltip, TooltipType type) {
		resolveUnlock(stack)
			.ifPresent(recipeId -> tooltip.accept(Text.translatable("item.arcane_pages.knowledge_book.unlocks", unlockName(recipeId)).formatted(Formatting.GRAY)));
	}

	private Optional<Identifier> resolveUnlock(ItemStack stack) {
		KnowledgeUnlockData data = stack.get(ModComponents.KNOWLEDGE_UNLOCK_DATA);
		if (data == null || data.unlocks().isEmpty()) {
			return Optional.empty();
		}

		return data.unlocks().stream().findFirst();
	}

	private Text unlockName(Identifier recipeId) {
		return Text.translatable("item." + recipeId.getNamespace() + "." + recipeId.getPath());
	}
}
