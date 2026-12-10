package com.crimsonring;

import com.crimsonring.net.*;
import com.crimsonring.item.ModItems;
import com.crimsonring.data.ModAttachments;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CrimsonRing implements ModInitializer {
	public static final String MOD_ID = "crimsonring";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModItems.register();
		ModAttachments.register();

		// Paquetes cliente -> servidor (teclas)
		PayloadTypeRegistry.playC2S().register(ToggleArmorPayload.ID, ToggleArmorPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(ToggleSwordPayload.ID, ToggleSwordPayload.CODEC);
		// Paquete servidor -> cliente (estado + efectos)
		PayloadTypeRegistry.playS2C().register(RingSyncPayload.ID, RingSyncPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(ToggleArmorPayload.ID,
				(payload, context) -> RingManager.toggleArmor(context.player()));
		ServerPlayNetworking.registerGlobalReceiver(ToggleSwordPayload.ID,
				(payload, context) -> RingManager.toggleSword(context.player()));

		RingManager.registerEvents();
		LOGGER.info("Anillo Carmesí cargado.");
	}
}
