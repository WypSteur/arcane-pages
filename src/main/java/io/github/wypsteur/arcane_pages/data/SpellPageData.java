package io.github.wypsteur.arcane_pages.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.Identifier;

import java.util.Optional;

public record SpellPageData(
	String pageType,
	Identifier pageId,
	Optional<Identifier> essenceId,
	Optional<Identifier> formId,
	Optional<Identifier> modifierId
) {
	public static final Codec<SpellPageData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.STRING.fieldOf("page_type").forGetter(SpellPageData::pageType),
		Identifier.CODEC.fieldOf("page_id").forGetter(SpellPageData::pageId),
		Identifier.CODEC.optionalFieldOf("essence_id").forGetter(SpellPageData::essenceId),
		Identifier.CODEC.optionalFieldOf("form_id").forGetter(SpellPageData::formId),
		Identifier.CODEC.optionalFieldOf("modifier_id").forGetter(SpellPageData::modifierId)
	).apply(instance, SpellPageData::new));

	public static final PacketCodec<RegistryByteBuf, SpellPageData> PACKET_CODEC = PacketCodec.tuple(
		PacketCodecs.STRING,
		SpellPageData::pageType,
		Identifier.PACKET_CODEC,
		SpellPageData::pageId,
		PacketCodecs.optional(Identifier.PACKET_CODEC),
		SpellPageData::essenceId,
		PacketCodecs.optional(Identifier.PACKET_CODEC),
		SpellPageData::formId,
		PacketCodecs.optional(Identifier.PACKET_CODEC),
		SpellPageData::modifierId,
		SpellPageData::new
	);
}
