package io.github.wypsteur.arcane_pages.data;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.Identifier;

import java.util.HashSet;
import java.util.Set;

public record KnowledgeUnlockData(Set<Identifier> unlocks) {
	public static final Codec<KnowledgeUnlockData> CODEC = Identifier.CODEC.listOf()
		.xmap(unlocks -> new KnowledgeUnlockData(Set.copyOf(unlocks)), data -> data.unlocks().stream().toList());

	public static final PacketCodec<RegistryByteBuf, KnowledgeUnlockData> PACKET_CODEC = PacketCodecs
		.collection(HashSet::new, Identifier.PACKET_CODEC)
		.xmap(KnowledgeUnlockData::new, data -> new HashSet<>(data.unlocks()))
		.cast();

	public boolean hasUnlocked(Identifier unlockId) {
		return unlocks.contains(unlockId);
	}
}
