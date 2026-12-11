package com.crimsonring.client;

import com.crimsonring.CrimsonRing;
import com.crimsonring.client.render.BackSwordFeatureRenderer;
import com.crimsonring.client.render.PartialArmorFeatureRenderer;
import com.crimsonring.client.render.RingOnHandFeatureRenderer;
import com.crimsonring.net.RingSyncPayload;
import com.crimsonring.net.ToggleArmorPayload;
import com.crimsonring.net.ToggleSwordPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class CrimsonRingClient implements ClientModInitializer {
	/*
	 * Estas dos teclas aparecen en Opciones > Controles > "Anillo Carmesí".
	 * Ahí el jugador elige la tecla (o botón del mouse) que le resulte más cómoda.
	 */
	public static final KeyBinding ARMOR_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.crimsonring.armor", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.crimsonring"));
	public static final KeyBinding SWORD_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.crimsonring.sword", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.crimsonring"));

	@Override
	public void onInitializeClient() {
		// Teclas -> servidor
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (ARMOR_KEY.wasPressed()) {
				if (client.player != null) ClientPlayNetworking.send(new ToggleArmorPayload());
			}
			while (SWORD_KEY.wasPressed()) {
				if (client.player != null) ClientPlayNetworking.send(new ToggleSwordPayload());
			}
		});

		// Estado y efectos enviados por el servidor
		ClientPlayNetworking.registerGlobalReceiver(RingSyncPayload.ID, (payload, context) -> {
			ClientState.set(payload.player(), payload.armor(), payload.sword());
			if (payload.effect() == 0) ClientAnim.startTransform(payload.player());
		});

		ClientTickEvents.END_WORLD_TICK.register(ClientAnim::tick);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			ClientState.clear();
			ClientAnim.clear();
		});

		// Modelo del antebrazo blindado (modo sin armadura)
		EntityModelLayerRegistry.registerModelLayer(PartialArmorFeatureRenderer.LAYER, PartialArmorFeatureRenderer::createModel);

		// Espada en la espalda, anillo en la mano y antebrazo blindado
		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
			if (renderer instanceof PlayerEntityRenderer playerRenderer) {
				helper.register(new BackSwordFeatureRenderer(playerRenderer));
				helper.register(new RingOnHandFeatureRenderer(playerRenderer));
				helper.register(new PartialArmorFeatureRenderer(playerRenderer,
						context.getModelLoader().getModelPart(PartialArmorFeatureRenderer.LAYER)));
			}
		});

		// Animación en pantalla: solo un destello rojo (ya no se dibuja el anillo)
		HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
			MinecraftClient mc = MinecraftClient.getInstance();
			if (mc.player == null) return;
			int remaining = ClientAnim.transformTicks(mc.player.getUuid());
			if (remaining <= 0) return;

			float progress = 1f - (remaining - tickCounter.getTickDelta(false)) / ClientAnim.TRANSFORM_TICKS;
			float pulse = MathHelper.sin(MathHelper.clamp(progress, 0f, 1f) * (float) Math.PI);
			int w = ctx.getScaledWindowWidth();
			int h = ctx.getScaledWindowHeight();

			int alpha = (int) (pulse * 120);
			ctx.fill(0, 0, w, h, (alpha << 24) | 0x8A0000);
		});

		CrimsonRing.LOGGER.info("Cliente de Anillo Carmesí listo.");
	}
}
