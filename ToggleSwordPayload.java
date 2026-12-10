package com.crimsonring.net;

import com.crimsonring.CrimsonRing;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ToggleSwordPayload() implements CustomPayload {
	public static final Id<ToggleSwordPayload> ID = new Id<>(Identifier.of(CrimsonRing.MOD_ID, "toggle_sword"));
	public static final PacketCodec<RegistryByteBuf, ToggleSwordPayload> CODEC = PacketCodec.unit(new ToggleSwordPayload());

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
