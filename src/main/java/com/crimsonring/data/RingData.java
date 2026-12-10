package com.crimsonring.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.ItemStack;

import java.util.List;

/** Estado persistente del jugador: armadura activa, espada activa y la armadura original guardada. */
public record RingData(boolean armorActive, boolean swordActive, List<ItemStack> savedArmor) {
	public static final RingData EMPTY = new RingData(false, false, List.of());

	public static final Codec<RingData> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.BOOL.optionalFieldOf("armor", false).forGetter(RingData::armorActive),
			Codec.BOOL.optionalFieldOf("sword", false).forGetter(RingData::swordActive),
			ItemStack.OPTIONAL_CODEC.listOf().optionalFieldOf("saved", List.of()).forGetter(RingData::savedArmor)
	).apply(i, RingData::new));

	public RingData withSword(boolean value) {
		return new RingData(armorActive, value, savedArmor);
	}
}
