package io.github.wypsteur.arcane_pages.mixin;

import io.github.wypsteur.arcane_pages.enchanting.SpellbookRechargeService;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.block.EnchantingTableBlock;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.screen.EnchantmentScreenHandler;
import net.minecraft.screen.Property;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentScreenHandler.class)
public abstract class EnchantmentScreenHandlerMixin {
	@Shadow
	@Final
	private Inventory inventory;

	@Shadow
	@Final
	private ScreenHandlerContext context;

	@Shadow
	@Final
	private Random random;

	@Shadow
	@Final
	private Property seed;

	@Shadow
	@Final
	public int[] enchantmentPower;

	@Shadow
	@Final
	public int[] enchantmentId;

	@Shadow
	@Final
	public int[] enchantmentLevel;

	@Inject(method = "onContentChanged", at = @At("TAIL"))
	private void arcane_pages$showRechargeOptions(Inventory changedInventory, CallbackInfo ci) {
		if (changedInventory != this.inventory) {
			return;
		}

		ItemStack stack = changedInventory.getStack(0);
		if (!SpellbookRechargeService.isRechargeable(stack) && !SpellbookRechargeService.isArcanePaperInput(stack)) {
			return;
		}

		if (SpellbookRechargeService.isArcanePaperInput(stack)) {
			showArcanePaperOption(stack);
			((ScreenHandler) (Object) this).sendContentUpdates();
			return;
		}

		this.context.run((world, pos) -> {
			int bookshelfPower = 0;
			for (net.minecraft.util.math.BlockPos offset : EnchantingTableBlock.POWER_PROVIDER_OFFSETS) {
				if (EnchantingTableBlock.canAccessPowerProvider(world, pos, offset)) {
					bookshelfPower++;
				}
			}

			this.random.setSeed(this.seed.get());
			int clueId = world.getRegistryManager()
				.getOrThrow(RegistryKeys.ENCHANTMENT)
				.getIndexedEntries()
				.size() > 0 ? 0 : -1;

			for (int option = 0; option < 3; option++) {
				int power = EnchantmentHelper.calculateRequiredExperienceLevel(this.random, option, bookshelfPower, stack);
				this.enchantmentPower[option] = isOptionAvailable(stack, option, bookshelfPower) && power >= option + 1 ? power : 0;
				this.enchantmentId[option] = this.enchantmentPower[option] > 0 ? clueId : -1;
				this.enchantmentLevel[option] = this.enchantmentPower[option] > 0 ? option + 1 : -1;
			}

			((ScreenHandler) (Object) this).sendContentUpdates();
		});
	}

	@Inject(method = "onButtonClick", at = @At("HEAD"), cancellable = true)
	private void arcane_pages$rechargeSpellbook(PlayerEntity player, int buttonId, CallbackInfoReturnable<Boolean> cir) {
		if (buttonId < 0 || buttonId >= this.enchantmentPower.length) {
			return;
		}

		ItemStack stack = this.inventory.getStack(0);
		if (!SpellbookRechargeService.isRechargeable(stack) && !SpellbookRechargeService.isArcanePaperInput(stack)) {
			return;
		}

		int enchantmentPower = this.enchantmentPower[buttonId];
		int xpCost = buttonId + 1;
		ItemStack lapis = this.inventory.getStack(1);
		if (lapis.isEmpty() || lapis.getCount() < xpCost || !lapis.isOf(Items.LAPIS_LAZULI)) {
			cir.setReturnValue(false);
			return;
		}

		if (enchantmentPower <= 0 || (player.experienceLevel < xpCost || player.experienceLevel < enchantmentPower) && !player.isInCreativeMode()) {
			cir.setReturnValue(false);
			return;
		}

		this.context.run((world, pos) -> {
			ItemStack result = SpellbookRechargeService.isArcanePaperInput(stack)
				? SpellbookRechargeService.createArcanePaperStack()
				: SpellbookRechargeService.createRechargedStack(stack);
			if (result.isEmpty()) {
				return;
			}

			player.applyEnchantmentCosts(stack, xpCost);
			lapis.decrementUnlessCreative(xpCost, player);
			if (lapis.isEmpty()) {
				this.inventory.setStack(1, ItemStack.EMPTY);
			}

			this.inventory.setStack(0, result);
			player.incrementStat(Stats.ENCHANT_ITEM);
			if (player instanceof ServerPlayerEntity serverPlayer) {
				Criteria.ENCHANTED_ITEM.trigger(serverPlayer, result, xpCost);
			}

			this.inventory.markDirty();
			this.seed.set(player.getEnchantingTableSeed());
			((EnchantmentScreenHandler) (Object) this).onContentChanged(this.inventory);
			world.playSound(null, pos, SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.BLOCKS, 1.0F, world.random.nextFloat() * 0.1F + 0.9F);
		});

		cir.setReturnValue(true);
	}

	private void showArcanePaperOption(ItemStack stack) {
		this.random.setSeed(this.seed.get());
		for (int option = 0; option < 3; option++) {
			int power = EnchantmentHelper.calculateRequiredExperienceLevel(this.random, option, 0, new ItemStack(Items.BOOK));
			this.enchantmentPower[option] = option == 0 && power >= 1 ? power : 0;
			this.enchantmentId[option] = option == 0 && this.enchantmentPower[option] > 0 ? 0 : -1;
			this.enchantmentLevel[option] = option == 0 && this.enchantmentPower[option] > 0 ? 1 : -1;
		}
	}

	private static boolean isOptionAvailable(ItemStack stack, int option, int bookshelfPower) {
		if (SpellbookRechargeService.isArcanePaperInput(stack)) {
			return option == 0;
		}

		return switch (option) {
			case 0 -> true;
			case 1 -> bookshelfPower >= 8;
			case 2 -> bookshelfPower >= 15;
			default -> false;
		};
	}
}
