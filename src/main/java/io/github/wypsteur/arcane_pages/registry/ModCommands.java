package io.github.wypsteur.arcane_pages.registry;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.wypsteur.arcane_pages.ArcanePagesMod;
import io.github.wypsteur.arcane_pages.knowledge.SpellKnowledgeService;
import io.github.wypsteur.arcane_pages.data.SpellDefinition;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import io.github.wypsteur.arcane_pages.spell.SpellCastingService;
import io.github.wypsteur.arcane_pages.spell.SpellRegistry;
import net.minecraft.command.argument.IdentifierArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class ModCommands {
	private ModCommands() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> registerDebugCommands(dispatcher));
	}

	private static void registerDebugCommands(CommandDispatcher<ServerCommandSource> dispatcher) {
		dispatcher.register(CommandManager.literal("arcane_pages")
			.requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
			.then(CommandManager.literal("debug")
				.then(CommandManager.literal("unlock_all")
					.executes(context -> unlockAll(context.getSource())))
				.then(CommandManager.literal("unlock_spell")
					.then(CommandManager.argument("spell", IdentifierArgumentType.identifier())
						.executes(context -> unlockSpell(context.getSource(), IdentifierArgumentType.getIdentifier(context, "spell")))))
				.then(CommandManager.literal("forget_spell")
					.then(CommandManager.argument("page", IdentifierArgumentType.identifier())
						.executes(context -> forgetPage(context.getSource(), IdentifierArgumentType.getIdentifier(context, "page")))))
				.then(CommandManager.literal("unlock_recipe")
					.then(CommandManager.argument("recipe", IdentifierArgumentType.identifier())
						.executes(context -> unlockRecipe(context.getSource(), IdentifierArgumentType.getIdentifier(context, "recipe")))))
				.then(CommandManager.literal("chill_seal_self")
					.executes(context -> castChillSealSelf(context.getSource())))));
	}

	private static int unlockAll(ServerCommandSource source) throws CommandSyntaxException {
		ServerPlayerEntity player = source.getPlayerOrThrow();
		int unlocked = SpellKnowledgeService.unlockAll(player, ModItems.PAGE_RECIPE_UNLOCKS);
		source.sendFeedback(() -> Text.literal("Unlocked " + unlocked + " Arcane Pages page recipes."), false);
		return unlocked;
	}

	private static int unlockSpell(ServerCommandSource source, Identifier spellId) throws CommandSyntaxException {
		ServerPlayerEntity player = source.getPlayerOrThrow();
		SpellDefinition spell = SpellRegistry.get(spellId).orElse(null);
		if (spell == null) {
			source.sendError(Text.literal("Unknown spell: " + spellId));
			return 0;
		}

		int unlocked = 0;
		if (SpellKnowledgeService.unlock(player, pageRecipeId(spell.essence() + "_essence_page"))) {
			unlocked++;
		}
		if (SpellKnowledgeService.unlock(player, pageRecipeId(spell.form() + "_form_page"))) {
			unlocked++;
		}

		int unlockedCount = unlocked;
		source.sendFeedback(() -> Text.literal("Unlocked " + unlockedCount + " page recipes for " + spellId + "."), false);
		return unlockedCount;
	}

	private static int forgetPage(ServerCommandSource source, Identifier pageId) throws CommandSyntaxException {
		ServerPlayerEntity player = source.getPlayerOrThrow();
		Identifier recipeId = normalizePageRecipeId(pageId);
		if (!ModItems.PAGE_RECIPE_UNLOCKS.contains(recipeId)) {
			source.sendError(Text.literal("Unknown page recipe: " + pageId));
			return 0;
		}

		boolean forgotten = SpellKnowledgeService.forget(player, recipeId);
		source.sendFeedback(() -> Text.literal(forgotten ? "Forgot recipe " + recipeId + "." : "Recipe was not unlocked: " + recipeId + "."), false);
		return forgotten ? 1 : 0;
	}

	private static int unlockRecipe(ServerCommandSource source, Identifier recipeId) throws CommandSyntaxException {
		ServerPlayerEntity player = source.getPlayerOrThrow();
		Identifier normalizedRecipeId = normalizePageRecipeId(recipeId);
		boolean unlocked = SpellKnowledgeService.unlock(player, normalizedRecipeId);
		source.sendFeedback(() -> Text.literal(unlocked ? "Unlocked recipe " + normalizedRecipeId + "." : "Already unlocked recipe " + normalizedRecipeId + "."), false);
		return unlocked ? 1 : 0;
	}

	private static Identifier pageRecipeId(String path) {
		return ArcanePagesMod.id(path);
	}

	private static Identifier normalizePageRecipeId(Identifier id) {
		Identifier arcaneId = ArcanePagesMod.id(id.getPath());
		if ("minecraft".equals(id.getNamespace()) && ModItems.PAGE_RECIPE_UNLOCKS.contains(arcaneId)) {
			return arcaneId;
		}

		return id;
	}

	private static int castChillSealSelf(ServerCommandSource source) throws CommandSyntaxException {
		ServerPlayerEntity player = source.getPlayerOrThrow();
		SpellCastResult result = SpellCastingService.castDebugSpellOnSelf(source.getWorld(), player, SpellRegistry.CHILL_SEAL_ID);
		if (!result.success()) {
			result.message().ifPresent(source::sendError);
			return 0;
		}

		source.sendFeedback(() -> Text.literal("Cast debug Chill Seal on self."), false);
		return 1;
	}
}
