package com.crimsonring.net;

import com.crimsonring.CrimsonRing;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

/**
 * Servidor -> clientes. Informa del estado de un jugador (armadura/espada) para dibujar la espada
 * en la espalda y animar. effect: -1 = solo sincronizar, 0 = armadura ON, 1 = armadura OFF,
 * 2 = espada ON, 3 = espada OFF.
 */
public record RingSyncPayload(UUID player, boolean armor, boolean sword, int effect) implements CustomPayload {
	public static final Id<RingSyncPayload> ID = new Id<>(Identifier.of(CrimsonRing.MOD_ID, "ring_sync"));
	public static final PacketCodec<RegistryByteBuf, RingSyncPayload> CODEC = PacketCodec.tuple(
			Uuids.PACKET_CODEC, RingSyncPayload::player,
			PacketCodecs.BOOL, RingSyncPayload::armor,
			PacketCodecs.BOOL, RingSyncPayload::sword,
			PacketCodecs.INTEGER, RingSyncPayload::effect,
			RingSyncPayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
