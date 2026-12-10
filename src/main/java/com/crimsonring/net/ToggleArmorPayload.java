package com.crimsonring.net;

import com.crimsonring.CrimsonRing;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ToggleArmorPayload() implements CustomPayload {
	public static final Id<ToggleArmorPayload> ID = new Id<>(Identifier.of(CrimsonRing.MOD_ID, "toggle_armor"));
	public static final PacketCodec<RegistryByteBuf, ToggleArmorPayload> CODEC = PacketCodec.unit(new ToggleArmorPayload());

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
