package io.github.wypsteur.arcane_pages.knowledge;

import io.github.wypsteur.arcane_pages.ArcanePagesMod;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.recipe.Recipe;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

import java.util.List;

public final class SpellKnowledgeService {
	private static final String TAG_PREFIX = ArcanePagesMod.MOD_ID + ".recipe_knowledge.";

	private SpellKnowledgeService() {
	}

	public static boolean hasUnlocked(PlayerEntity player, Identifier recipeId) {
		return player.getCommandTags().contains(tag(recipeId));
	}

	public static boolean unlock(PlayerEntity player, Identifier recipeId) {
		boolean added = player.addCommandTag(tag(recipeId));
		if (player instanceof ServerPlayerEntity serverPlayer) {
			serverPlayer.unlockRecipes(List.of(recipeKey(recipeId)));
		}

		return added;
	}

	public static boolean forget(PlayerEntity player, Identifier recipeId) {
		boolean removed = player.removeCommandTag(tag(recipeId));
		if (player instanceof ServerPlayerEntity serverPlayer && player.getEntityWorld() instanceof ServerWorld serverWorld) {
			serverWorld.getRecipeManager().get(recipeKey(recipeId))
				.ifPresent(recipe -> serverPlayer.lockRecipes(List.of(recipe)));
		}

		return removed;
	}

	public static int unlockAll(PlayerEntity player, Iterable<Identifier> recipeIds) {
		int unlocked = 0;
		for (Identifier recipeId : recipeIds) {
			if (unlock(player, recipeId)) {
				unlocked++;
			}
		}

		return unlocked;
	}

	private static RegistryKey<Recipe<?>> recipeKey(Identifier recipeId) {
		return RegistryKey.of(RegistryKeys.RECIPE, recipeId);
	}

	private static String tag(Identifier recipeId) {
		return TAG_PREFIX + recipeId.getNamespace() + "." + recipeId.getPath();
	}
}
