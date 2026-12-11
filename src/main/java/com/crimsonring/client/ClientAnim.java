package com.crimsonring.client;

import com.crimsonring.item.CrimsonSwordItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Temporizadores de las animaciones del cliente (transformación y desenfundar espada). */
public final class ClientAnim {
	public static final int TRANSFORM_TICKS = 40; // debe coincidir con RingManager.TRANSFORM_TICKS
	public static final int DRAW_TICKS = 12;

	private static final Map<UUID, Integer> TRANSFORM = new HashMap<>();
	private static final Map<UUID, Integer> DRAW = new HashMap<>();
	private static final Set<UUID> HOLDING = new HashSet<>();

	public static void startTransform(UUID id) {
		TRANSFORM.put(id, TRANSFORM_TICKS);
	}

	public static void tick(ClientWorld world) {
		TRANSFORM.replaceAll((k, v) -> v - 1);
		TRANSFORM.values().removeIf(v -> v <= 0);
		DRAW.replaceAll((k, v) -> v - 1);
		DRAW.values().removeIf(v -> v <= 0);

		for (AbstractClientPlayerEntity p : world.getPlayers()) {
			boolean holding = p.getMainHandStack().getItem() instanceof CrimsonSwordItem;
			if (holding) {
				if (HOLDING.add(p.getUuid())) {
					// Acaba de seleccionar la ranura de la espada -> la saca de la espalda
					DRAW.put(p.getUuid(), DRAW_TICKS);
					world.playSound(p.getX(), p.getY(), p.getZ(), SoundEvents.ITEM_TRIDENT_RETURN,
							SoundCategory.PLAYERS, 0.8f, 1.3f, false);
				}
			} else {
				HOLDING.remove(p.getUuid());
			}
		}
	}

	/** Ticks restantes de la transformación (0 = no está transformándose). */
	public static int transformTicks(UUID id) {
		return TRANSFORM.getOrDefault(id, 0);
	}

	/** Progreso 0..1 de sacar la espada, o -1 si no está animando. */
	public static float drawProgress(UUID id) {
		Integer t = DRAW.get(id);
		if (t == null) return -1f;
		float partial = MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(false);
		float p = 1f - (t - partial) / DRAW_TICKS;
		return Math.max(0f, Math.min(1f, p));
	}

	public static void clear() {
		TRANSFORM.clear();
		DRAW.clear();
		HOLDING.clear();
	}

	private ClientAnim() {}
}
