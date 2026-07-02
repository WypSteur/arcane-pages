package io.github.wypsteur.arcane_pages.spell.action;

import io.github.wypsteur.arcane_pages.spell.SpellCastContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.List;

final class NearbyLivingEntityCollector {
	private NearbyLivingEntityCollector() {
	}

	static List<LivingEntity> collect(SpellCastContext context, boolean includeCaster) {
		return collect(context, includeCaster, false);
	}

	static List<LivingEntity> collect(SpellCastContext context, boolean includeCaster, boolean hostilesOnly) {
		double radius = Math.max(0.0D, context.spell().rangeBlocks());
		double radiusSquared = radius * radius;
		Box box = context.player().getBoundingBox().expand(radius);
		List<LivingEntity> entities = new ArrayList<>();

		if (includeCaster && !hostilesOnly) {
			entities.add(context.player());
		}

		for (LivingEntity entity : context.world().getEntitiesByClass(LivingEntity.class, box, entity -> entity.isAlive() && !entity.isSpectator())) {
			if (entity == context.player()) {
				continue;
			}

			if ((!hostilesOnly || entity instanceof HostileEntity) && entity.squaredDistanceTo(context.player()) <= radiusSquared) {
				entities.add(entity);
			}
		}

		return entities;
	}
}
