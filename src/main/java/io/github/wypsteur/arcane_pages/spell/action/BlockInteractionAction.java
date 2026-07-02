package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.config.ArcanePagesConfig;
import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import io.github.wypsteur.arcane_pages.spell.SpellCastResult;
import net.minecraft.block.AbstractCandleBlock;
import net.minecraft.block.AbstractFireBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.CandleBlock;
import net.minecraft.block.CandleCakeBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class BlockInteractionAction implements SpellAction {
	@Override
	public SpellCastResult execute(SpellCastContext context, SpellActionSpec spec) {
		BlockPos pos = context.target().blockPos().orElse(null);
		Direction side = context.target().blockSide().orElse(Direction.UP);
		if (pos == null) {
			return SpellCastResult.ok();
		}

		return tryInteract(context.world(), pos, side) ? SpellCastResult.ok() : SpellCastResult.silentFail();
	}

	public static boolean canInteract(World world, BlockPos pos, Direction side) {
		BlockState state = world.getBlockState(pos);
		return canRelight(state) || canIgnite(world, pos.offset(side), side);
	}

	private static boolean tryInteract(ServerWorld world, BlockPos pos, Direction side) {
		BlockState state = world.getBlockState(pos);
		if (canRelight(state)) {
			world.setBlockState(pos, relitState(state), Block.NOTIFY_ALL);
			world.playSound(null, pos, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F, 1.0F);
			return true;
		}

		BlockPos firePos = pos.offset(side);
		if (!canIgnite(world, firePos, side)) {
			return false;
		}

		world.setBlockState(firePos, AbstractFireBlock.getState(world, firePos), Block.NOTIFY_ALL);
		world.playSound(null, firePos, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F, 1.0F);
		return true;
	}

	private static boolean canRelight(BlockState state) {
		return CampfireBlock.canBeLit(state) || CandleBlock.canBeLit(state) || CandleCakeBlock.canBeLit(state);
	}

	private static BlockState relitState(BlockState state) {
		if (CampfireBlock.canBeLit(state)) {
			return state.with(CampfireBlock.LIT, true);
		}

		return state.with(AbstractCandleBlock.LIT, true);
	}

	private static boolean canIgnite(World world, BlockPos pos, Direction side) {
		return ArcanePagesConfig.FIRE_SPELLS_CAN_IGNITE_BLOCKS && AbstractFireBlock.canPlaceAt(world, pos, side);
	}
}
