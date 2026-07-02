package io.github.wypsteur.arcane_pages.mixin;

import io.github.wypsteur.arcane_pages.knowledge.SpellKnowledgeService;
import io.github.wypsteur.arcane_pages.registry.ModItems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(CraftingScreenHandler.class)
public abstract class CraftingScreenHandlerMixin {
	@Inject(method = "updateResult", at = @At("HEAD"), cancellable = true)
	private static void arcane_pages$updateResultWithKnowledgeLock(
		ScreenHandler handler,
		ServerWorld world,
		PlayerEntity player,
		RecipeInputInventory inputInventory,
		CraftingResultInventory resultInventory,
		RecipeEntry<CraftingRecipe> recipeEntry,
		CallbackInfo ci
	) {
		CraftingRecipeInput input = inputInventory.createRecipeInput();
		ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
		ItemStack result = ItemStack.EMPTY;
		Optional<RecipeEntry<CraftingRecipe>> recipe = world.getServer().getRecipeManager()
			.getFirstMatch(RecipeType.CRAFTING, input, world, recipeEntry);

		if (recipe.isPresent()) {
			RecipeEntry<CraftingRecipe> entry = recipe.get();
			Identifier recipeId = entry.id().getValue();
			boolean lockedPageRecipe = ModItems.PAGE_RECIPE_UNLOCKS.contains(recipeId)
				&& !SpellKnowledgeService.hasUnlocked(player, recipeId);

			if (!lockedPageRecipe && resultInventory.shouldCraftRecipe(serverPlayer, entry)) {
				ItemStack crafted = entry.value().craft(input, world.getRegistryManager());
				if (crafted.isItemEnabled(world.getEnabledFeatures())) {
					result = crafted;
				}
			}
		}

		resultInventory.setStack(0, result);
		handler.setReceivedStack(0, result);
		serverPlayer.networkHandler.sendPacket(new ScreenHandlerSlotUpdateS2CPacket(
			handler.syncId,
			handler.nextRevision(),
			0,
			result
		));
		ci.cancel();
	}
}
