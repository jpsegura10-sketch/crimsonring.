package com.crimsonring.client;

import com.crimsonring.item.CrimsonSwordItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;

import java.util.*;

/** Temporizadores y poses de las animaciones del cliente. */
public final class ClientAnim {
	public static final int TRANSFORM_TICKS = 40; // debe coincidir con RingManager.TRANSFORM_TICKS
	public static final int DRAW_TICKS = 16;      // duración de sacar la espada de la espalda
	public static final float GRAB = 0.38f;       // momento en que la espada sale de la espalda (0..1)

	private static final Map<UUID, Integer> TRANSFORM = new HashMap<>();
	private static final Map<UUID, Integer> DRAW = new HashMap<>();
	private static final Map<UUID, Integer> COMBO = new HashMap<>();
	private static final Set<UUID> HOLDING = new HashSet<>();
	private static final Set<UUID> SWINGING = new HashSet<>();

	public static void startTransform(UUID id) {
		TRANSFORM.put(id, TRANSFORM_TICKS);
	}

	public static void tick(ClientWorld world) {
		TRANSFORM.replaceAll((k, v) -> v - 1);
		TRANSFORM.values().removeIf(v -> v <= 0);

		DRAW.replaceAll((k, v) -> v - 1);
		int grabTick = DRAW_TICKS - Math.round(GRAB * DRAW_TICKS);
		for (Map.Entry<UUID, Integer> e : DRAW.entrySet()) {
			if (e.getValue() == grabTick) {
				PlayerEntity pl = world.getPlayerByUuid(e.getKey());
				if (pl != null) {
					world.playSound(pl.getX(), pl.getY(), pl.getZ(), SoundEvents.ITEM_TRIDENT_RETURN,
							SoundCategory.PLAYERS, 0.9f, 1.5f, false);
				}
			}
		}
		DRAW.values().removeIf(v -> v <= 0);

		for (AbstractClientPlayerEntity p : world.getPlayers()) {
			UUID id = p.getUuid();
			boolean holding = p.getMainHandStack().getItem() instanceof CrimsonSwordItem;
			if (holding) {
				// Con armadura la espada venía de la espalda -> animación de desenfundar.
				// Sin armadura la espada se materializa en la mano, sin animación.
				if (HOLDING.add(id) && ClientState.armorActive(id)) DRAW.put(id, DRAW_TICKS);
			} else {
				HOLDING.remove(id);
			}

			// Cada golpe nuevo cambia el tipo de tajo (combo)
			if (p.handSwinging) {
				if (SWINGING.add(id)) COMBO.merge(id, 1, Integer::sum);
			} else {
				SWINGING.remove(id);
			}
		}
	}

	public static int transformTicks(UUID id) {
		return TRANSFORM.getOrDefault(id, 0);
	}

	/** Progreso 0..1 de sacar la espada, o -1 si no está animando. */
	public static float drawProgress(UUID id) {
		Integer t = DRAW.get(id);
		if (t == null) return -1f;
		float partial = MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(false);
		return MathHelper.clamp(1f - (t - partial) / DRAW_TICKS, 0f, 1f);
	}

	/** Mientras la mano aún va hacia la empuñadura, la espada sigue en la espalda y no se dibuja en la mano. */
	public static boolean hideHeld(UUID id) {
		float p = drawProgress(id);
		return p >= 0f && p < GRAB;
	}

	public static int combo(UUID id) {
		return COMBO.getOrDefault(id, 0);
	}

	public static float smooth(float k) {
		k = MathHelper.clamp(k, 0f, 1f);
		return k * k * (3f - 2f * k);
	}

	/** Pose del brazo al sacar la espada: alcanzar la empuñadura, tirar hacia arriba/atrás y bajarla al frente. */
	public static void applyDraw(ModelPart arm, float p, float sg) {
		float bp = arm.pitch, by = arm.yaw, br = arm.roll;
		if (p < GRAB) {                                   // 1) la mano sube hasta la empuñadura
			float k = smooth(p / GRAB);
			arm.pitch = MathHelper.lerp(k, bp, -3.35f);
			arm.yaw = MathHelper.lerp(k, by, 0f);
			arm.roll = MathHelper.lerp(k, br, 0.28f * sg);
		} else if (p < 0.55f) {                           // 2) tirón: la espada sale de la espalda
			float k = smooth((p - GRAB) / (0.55f - GRAB));
			arm.pitch = MathHelper.lerp(k, -3.35f, -3.7f);
			arm.yaw = MathHelper.lerp(k, 0f, -0.1f * sg);
			arm.roll = MathHelper.lerp(k, 0.28f * sg, 0.45f * sg);
		} else {                                          // 3) baja al frente hasta la pose de combate
			float k = smooth((p - 0.55f) / 0.45f);
			arm.pitch = MathHelper.lerp(k, -3.7f, bp);
			arm.yaw = MathHelper.lerp(k, -0.1f * sg, by);
			arm.roll = MathHelper.lerp(k, 0.45f * sg, br);
		}
	}

	/** Ataques con la espada: preparación -> golpe -> recuperación. Cambian con cada golpe (3 tipos). */
	public static void applySlash(ModelPart arm, float t, int combo, float sg) {
		float bp = arm.pitch, by = arm.yaw, br = arm.roll;
		float p1, y1, r1, p2, y2, r2;
		switch (combo % 3) {
			case 0 -> { // tajo diagonal desde arriba
				p1 = -2.7f; y1 = 0.25f * sg; r1 = -0.3f * sg;
				p2 = -0.8f; y2 = -0.6f * sg; r2 = 0.2f * sg;
			}
			case 1 -> { // tajo horizontal de derecha a izquierda
				p1 = -1.5f; y1 = 0.95f * sg; r1 = 0f;
				p2 = -1.45f; y2 = -1.0f * sg; r2 = 0f;
			}
			default -> { // estocada
				p1 = -0.5f; y1 = 0.3f * sg; r1 = 0.2f * sg;
				p2 = -1.65f; y2 = -0.05f * sg; r2 = 0f;
			}
		}
		if (t < 0.30f) {
			float k = smooth(t / 0.30f);
			arm.pitch = MathHelper.lerp(k, bp, p1);
			arm.yaw = MathHelper.lerp(k, by, y1);
			arm.roll = MathHelper.lerp(k, br, r1);
		} else if (t < 0.65f) {
			float k = smooth((t - 0.30f) / 0.35f);
			arm.pitch = MathHelper.lerp(k, p1, p2);
			arm.yaw = MathHelper.lerp(k, y1, y2);
			arm.roll = MathHelper.lerp(k, r1, r2);
		} else {
			float k = smooth((t - 0.65f) / 0.35f);
			arm.pitch = MathHelper.lerp(k, p2, bp);
			arm.yaw = MathHelper.lerp(k, y2, by);
			arm.roll = MathHelper.lerp(k, r2, br);
		}
	}

	public static void clear() {
		TRANSFORM.clear();
		DRAW.clear();
		COMBO.clear();
		HOLDING.clear();
		SWINGING.clear();
	}

	private ClientAnim() {}
}
