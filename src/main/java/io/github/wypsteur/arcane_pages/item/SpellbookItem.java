package io.github.wypsteur.arcane_pages.item;

import io.github.wypsteur.arcane_pages.data.SpellbookData;
import io.github.wypsteur.arcane_pages.registry.ModComponents;
import io.github.wypsteur.arcane_pages.spell.SpellRegistry;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import io.github.wypsteur.arcane_pages.spell.SpellCastingService;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import io.github.wypsteur.arcane_pages.spell.target.TargetResult;

import java.util.function.Consumer;

public class SpellbookItem extends Item {
	private static final int ITEM_BAR_STEPS = 13;
	private static final int CHARGE_BAR_COLOR = 0x8DDCFF;

	public SpellbookItem(Settings settings) {
		super(settings);
	}

	@Override
	public ActionResult use(World world, PlayerEntity player, Hand hand) {
		if (world.isClient()) {
			return SpellCastingService.canStartClientCast(world, player, player.getStackInHand(hand)) ? ActionResult.SUCCESS : ActionResult.FAIL;
		}

		SpellCastResult result = SpellCastingService.cast((ServerWorld) world, player, hand, player.getStackInHand(hand));
		result.message().ifPresent(message -> player.sendMessage(message, true));

		return result.success() ? ActionResult.SUCCESS_SERVER : ActionResult.FAIL;
	}

	@Override
	public ActionResult useOnEntity(ItemStack stack, PlayerEntity player, LivingEntity entity, Hand hand) {
		if (!SpellCastingService.usesTargetType(stack, "touch")) {
			return ActionResult.PASS;
		}

		if (entity.getEntityWorld().isClient()) {
			return ActionResult.SUCCESS;
		}

		SpellCastResult result = SpellCastingService.cast((ServerWorld) entity.getEntityWorld(), player, hand, stack, TargetResult.entity(entity));
		result.message().ifPresent(message -> player.sendMessage(message, true));

		return result.success() ? ActionResult.SUCCESS_SERVER : ActionResult.FAIL;
	}

	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		ItemStack stack = context.getStack();
		if (!SpellCastingService.canStartBlockCast(context.getWorld(), stack, context.getBlockPos(), context.getSide())) {
			return ActionResult.PASS;
		}

		PlayerEntity player = context.getPlayer();
		if (player == null) {
			return ActionResult.PASS;
		}

		if (context.getWorld().isClient()) {
			return ActionResult.SUCCESS;
		}

		SpellCastResult result = SpellCastingService.cast(
			(ServerWorld) context.getWorld(),
			player,
			context.getHand(),
			stack,
			TargetResult.block(context.getBlockPos(), context.getSide())
		);
		result.message().ifPresent(message -> player.sendMessage(message, true));

		return result.success() ? ActionResult.SUCCESS_SERVER : ActionResult.FAIL;
	}

	@Override
	public Text getName(ItemStack stack) {
		SpellbookData data = stack.get(ModComponents.SPELLBOOK_DATA);
		if (data == null) {
			return super.getName(stack);
		}

		return SpellRegistry.get(data.spellId())
			.<Text>map(spell -> Text.translatable("item.arcane_pages.spellbook.named", spell.spellName()))
			.orElseGet(() -> super.getName(stack));
	}

	@Override
	public boolean isItemBarVisible(ItemStack stack) {
		SpellbookData data = stack.get(ModComponents.SPELLBOOK_DATA);
		return data != null && data.maxCharge() > 0;
	}

	@Override
	public int getItemBarStep(ItemStack stack) {
		SpellbookData data = stack.get(ModComponents.SPELLBOOK_DATA);
		if (data == null) {
			return 0;
		}

		return Math.round(data.chargeRatio() * ITEM_BAR_STEPS);
	}

	@Override
	public int getItemBarColor(ItemStack stack) {
		return CHARGE_BAR_COLOR;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> tooltip, TooltipType type) {
		SpellbookData data = stack.get(ModComponents.SPELLBOOK_DATA);
		if (data != null) {
			tooltip.accept(Text.translatable("item.arcane_pages.spellbook.charge", data.currentCharge(), data.maxCharge()).formatted(Formatting.AQUA));
		}
	}
}
