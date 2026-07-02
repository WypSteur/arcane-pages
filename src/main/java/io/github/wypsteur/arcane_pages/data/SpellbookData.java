package io.github.wypsteur.arcane_pages.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.Identifier;

import java.util.Optional;

public record SpellbookData(
	Identifier spellId,
	int currentCharge,
	int maxCharge,
	boolean discharged,
	Optional<Identifier> modifierId
) {
	public static final Codec<SpellbookData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Identifier.CODEC.fieldOf("spell_id").forGetter(SpellbookData::spellId),
		Codec.INT.fieldOf("current_charge").forGetter(SpellbookData::currentCharge),
		Codec.INT.fieldOf("max_charge").forGetter(SpellbookData::maxCharge),
		Codec.BOOL.fieldOf("discharged").forGetter(SpellbookData::discharged),
		Identifier.CODEC.optionalFieldOf("modifier_id").forGetter(SpellbookData::modifierId)
	).apply(instance, SpellbookData::new));

	public static final PacketCodec<RegistryByteBuf, SpellbookData> PACKET_CODEC = PacketCodec.tuple(
		Identifier.PACKET_CODEC,
		SpellbookData::spellId,
		PacketCodecs.VAR_INT,
		SpellbookData::currentCharge,
		PacketCodecs.VAR_INT,
		SpellbookData::maxCharge,
		PacketCodecs.BOOLEAN,
		SpellbookData::discharged,
		PacketCodecs.optional(Identifier.PACKET_CODEC),
		SpellbookData::modifierId,
		SpellbookData::new
	);

	public float chargeRatio() {
		if (maxCharge <= 0) {
			return 0.0F;
		}

		return Math.clamp((float) currentCharge / (float) maxCharge, 0.0F, 1.0F);
	}
}
