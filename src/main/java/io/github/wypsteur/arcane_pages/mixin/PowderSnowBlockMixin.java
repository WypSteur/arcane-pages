package io.github.wypsteur.arcane_pages.mixin;

import io.github.wypsteur.arcane_pages.world.TemporaryFroststepManager;
import net.minecraft.block.PowderSnowBlock;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PowderSnowBlock.class)
public abstract class PowderSnowBlockMixin {
	@Inject(method = "canWalkOnPowderSnow", at = @At("HEAD"), cancellable = true)
	private static void arcane_pages$canFroststepOnPowderSnow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		if (TemporaryFroststepManager.isActive(entity)) {
			cir.setReturnValue(true);
		}
	}
}
