package io.github.wypsteur.arcane_pages.spell;

import io.github.wypsteur.arcane_pages.ArcanePagesMod;
import io.github.wypsteur.arcane_pages.data.SpellDefinition;
import io.github.wypsteur.arcane_pages.data.SpellbookData;
import io.github.wypsteur.arcane_pages.knowledge.SpellKnowledgeService;
import io.github.wypsteur.arcane_pages.registry.ModComponents;
import io.github.wypsteur.arcane_pages.spell.action.SpellActionPipeline;
import io.github.wypsteur.arcane_pages.spell.target.TargetResolverRegistry;
import io.github.wypsteur.arcane_pages.spell.target.TargetResult;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public final class SpellCastingService {
	private static final float UNKNOWN_KNOWLEDGE_BACKFIRE_POWER = 3.0F;
	private static final double UNKNOWN_KNOWLEDGE_BACKFIRE_OFFSET = 1.35D;

	private SpellCastingService() {
	}

	public static SpellCastResult cast(ServerWorld world, PlayerEntity player, Hand hand, ItemStack stack) {
		return cast(world, player, hand, stack, null);
	}

	public static SpellCastResult cast(ServerWorld world, PlayerEntity player, Hand hand, ItemStack stack, TargetResult forcedTarget) {
		SpellDefinition spell = resolveSpell(stack);
		SpellbookData data = stack.get(ModComponents.SPELLBOOK_DATA);
		if (data == null) {
			data = spell.createInitialSpellbookData();
			stack.set(ModComponents.SPELLBOOK_DATA, data);
		}
		SpellCooldownService.prepareStack(stack, spell);

		if (!knowsRequiredPages(player, spell)) {
			backfireUnknownKnowledge(world, player, hand);
			return SpellCastResult.silentFail();
		}

		if (data.discharged()) {
			return SpellCastResult.fail(Text.translatable("text.arcane_pages.spellbook.discharged"));
		}

		if (!SpellChargeService.canSpend(data, spell.chargeCost())) {
			return SpellCastResult.fail(Text.translatable("text.arcane_pages.spellbook.no_charge"));
		}

		if (SpellCooldownService.isOnCooldown(world, player, spell.cooldownGroup())) {
			return SpellCastResult.silentFail();
		}

		TargetResult target = forcedTarget == null ? TargetResolverRegistry.resolve(spell.targetType(), world, player, spell) : forcedTarget;
		if (!target.hasTarget()) {
			return SpellCastResult.silentFail();
		}

		SpellCastContext context = new SpellCastContext(world, player, hand, stack, spell, target);
		SpellCastResult actionResult = SpellActionPipeline.execute(context);
		if (!actionResult.success()) {
			return actionResult;
		}

		ItemStack chargedStack = SpellChargeService.spend(stack, spell);
		player.setStackInHand(hand, chargedStack);
		SpellCooldownService.prepareStack(chargedStack, spell);
		SpellCooldownService.apply(world, player, chargedStack, spell.cooldownGroup(), spell.cooldownTicks());

		return SpellCastResult.ok();
	}

	public static boolean canStartClientCast(World world, PlayerEntity player, ItemStack stack) {
		SpellDefinition spell = resolveSpell(stack);
		if ("looked_block".equals(spell.targetType())) {
			return player.raycast(spell.rangeBlocks(), 1.0F, false).getType() == HitResult.Type.BLOCK;
		}

		TargetResult target = TargetResolverRegistry.resolve(spell.targetType(), world, player, spell);
		return target.hasTarget();
	}

	public static SpellCastResult castDebugSpellOnSelf(ServerWorld world, PlayerEntity player, Identifier spellId) {
		SpellDefinition spell = SpellRegistry.get(spellId).orElse(null);
		if (spell == null) {
			return SpellCastResult.fail(Text.literal("Unknown debug spell: " + spellId));
		}

		ItemStack debugStack = ItemStack.EMPTY;
		SpellCastContext context = new SpellCastContext(world, player, Hand.MAIN_HAND, debugStack, spell, TargetResult.entity(player));
		return SpellActionPipeline.execute(context);
	}

	public static boolean canStartBlockCast(World world, ItemStack stack, BlockPos pos, Direction side) {
		return (hasAction(stack, "block_interaction") && io.github.wypsteur.arcane_pages.spell.action.BlockInteractionAction.canInteract(world, pos, side))
			|| hasAction(stack, "try_growth")
			|| hasAction(stack, "reveal_entities");
	}

	public static boolean usesTargetType(ItemStack stack, String targetType) {
		return targetType.equals(resolveSpell(stack).targetType());
	}

	private static boolean hasAction(ItemStack stack, String actionType) {
		return resolveSpell(stack).actions().stream().anyMatch(action -> actionType.equals(action.type()));
	}

	private static boolean knowsRequiredPages(PlayerEntity player, SpellDefinition spell) {
		return SpellKnowledgeService.hasUnlocked(player, ArcanePagesMod.id(spell.essence() + "_essence_page"))
			&& SpellKnowledgeService.hasUnlocked(player, ArcanePagesMod.id(spell.form() + "_form_page"));
	}

	private static void backfireUnknownKnowledge(ServerWorld world, PlayerEntity player, Hand hand) {
		player.setStackInHand(hand, ItemStack.EMPTY);
		Vec3d look = player.getRotationVec(1.0F);
		Vec3d horizontalLook = new Vec3d(look.x, 0.0D, look.z);
		if (horizontalLook.lengthSquared() < 0.0001D) {
			horizontalLook = Vec3d.fromPolar(0.0F, player.getYaw());
		}
		horizontalLook = horizontalLook.normalize();
		Vec3d explosionPos = new Vec3d(player.getX(), player.getY(), player.getZ())
			.add(horizontalLook.multiply(UNKNOWN_KNOWLEDGE_BACKFIRE_OFFSET))
			.add(0.0D, player.getStandingEyeHeight() * 0.55D, 0.0D);

		CreeperEntity source = EntityType.CREEPER.create(world, SpawnReason.TRIGGERED);
		if (source != null) {
			source.setPosition(explosionPos);
		}

		world.createExplosion(
			source,
			explosionPos.x,
			explosionPos.y,
			explosionPos.z,
			UNKNOWN_KNOWLEDGE_BACKFIRE_POWER,
			World.ExplosionSourceType.NONE
		);
	}

	private static SpellDefinition resolveSpell(ItemStack stack) {
		SpellbookData data = stack.get(ModComponents.SPELLBOOK_DATA);
		if (data == null) {
			return SpellRegistry.getDebugSpell();
		}

		return SpellRegistry.get(data.spellId()).orElse(SpellRegistry.getDebugSpell());
	}
}
