package io.github.wypsteur.arcane_pages.interaction;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;
import io.github.wypsteur.arcane_pages.screen.LecternBindingScreenHandler;

public final class LecternBindingHandler {
	private LecternBindingHandler() {
	}

	public static void register() {
		UseBlockCallback.EVENT.register(LecternBindingHandler::tryBind);
	}

	private static ActionResult tryBind(PlayerEntity player, World world, Hand hand, BlockHitResult hitResult) {
		if (!world.getBlockState(hitResult.getBlockPos()).isOf(Blocks.LECTERN)) {
			return ActionResult.PASS;
		}

		if (world.isClient()) {
			return ActionResult.SUCCESS;
		}

		if (player instanceof ServerPlayerEntity serverPlayer) {
			serverPlayer.openHandledScreen(new SimpleNamedScreenHandlerFactory(
				(syncId, playerInventory, playerEntity) -> new LecternBindingScreenHandler(syncId, playerInventory, playerEntity, world, hitResult.getBlockPos()),
				Text.translatable("container.arcane_pages.lectern_binding")
			));
		}

		return ActionResult.SUCCESS_SERVER;
	}
}
