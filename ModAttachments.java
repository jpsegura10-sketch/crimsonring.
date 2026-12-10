package com.crimsonring.data;

import com.crimsonring.CrimsonRing;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.util.Identifier;

public final class ModAttachments {
	public static final AttachmentType<RingData> RING_DATA = AttachmentRegistry.createPersistent(
			Identifier.of(CrimsonRing.MOD_ID, "ring_data"), RingData.CODEC);

	public static void register() {
		// Forzar la carga de la clase (el campo estático registra el attachment)
	}

	private ModAttachments() {}
}
