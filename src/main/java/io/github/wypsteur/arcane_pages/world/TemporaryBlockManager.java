package io.github.wypsteur.arcane_pages.world;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public final class TemporaryBlockManager {
	private static final Map<ServerWorld, Map<BlockPos, TemporaryBlock>> BLOCKS = new HashMap<>();

	private TemporaryBlockManager() {
	}

	public static void register() {
		ServerTickEvents.END_WORLD_TICK.register(TemporaryBlockManager::tick);
	}

	public static boolean place(ServerWorld world, BlockPos pos, BlockState temporaryState, int durationTicks) {
		BlockState originalState = world.getBlockState(pos);
		if (!originalState.isReplaceable()) {
			return false;
		}

		BlockPos immutablePos = pos.toImmutable();
		Map<BlockPos, TemporaryBlock> worldBlocks = BLOCKS.computeIfAbsent(world, ignored -> new HashMap<>());
		TemporaryBlock existing = worldBlocks.get(immutablePos);
		BlockState stateToRestore = existing == null ? originalState : existing.originalState();

		world.setBlockState(immutablePos, temporaryState, Block.NOTIFY_ALL);
		worldBlocks.put(immutablePos, new TemporaryBlock(stateToRestore, temporaryState, world.getTime() + durationTicks));
		return true;
	}

	private static void tick(ServerWorld world) {
		Map<BlockPos, TemporaryBlock> worldBlocks = BLOCKS.get(world);
		if (worldBlocks == null) {
			return;
		}

		Iterator<Map.Entry<BlockPos, TemporaryBlock>> iterator = worldBlocks.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<BlockPos, TemporaryBlock> entry = iterator.next();
			TemporaryBlock block = entry.getValue();
			if (world.getTime() < block.expiresAtTick()) {
				continue;
			}

			BlockPos pos = entry.getKey();
			if (world.getBlockState(pos).equals(block.temporaryState())) {
				world.setBlockState(pos, block.originalState(), Block.NOTIFY_ALL);
			}

			iterator.remove();
		}

		if (worldBlocks.isEmpty()) {
			BLOCKS.remove(world);
		}
	}

	private record TemporaryBlock(BlockState originalState, BlockState temporaryState, long expiresAtTick) {
	}
}
