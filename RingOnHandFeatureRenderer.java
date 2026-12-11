package com.crimsonring.client.render;

import com.crimsonring.client.ClientState;
import com.crimsonring.item.ModItems;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

/** Dibuja el anillo (modelo 3D) puesto en la mano izquierda mientras la armadura está activa. */
public class RingOnHandFeatureRenderer
		extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

	// ---------------- AJUSTES ----------------
	private static final float Y_PX = 8.8f;          // altura en el brazo (píxeles). El fondo del brazo es 10
	private static final float ARMOR_SCALE = 1.55f;  // el anillo se agranda para quedar por fuera de la manga de la armadura
	// -----------------------------------------

	private static final ItemStack RING = new ItemStack(ModItems.RING_WORN);

	public RingOnHandFeatureRenderer(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context) {
		super(context);
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
					   AbstractClientPlayerEntity player, float limbAngle, float limbDistance, float tickDelta,
					   float animationProgress, float headYaw, float headPitch) {
		if (player.isInvisible() || player.isSpectator()) return;
		if (!ClientState.armorActive(player.getUuid())) return;

		boolean armored = player.getEquippedStack(EquipmentSlot.CHEST).isOf(ModItems.CHESTPLATE);
		boolean slim = player.getSkinTextures().model() == SkinTextures.Model.SLIM;

		matrices.push();
		getContextModel().leftArm.rotate(matrices); // sigue al brazo, incluso en las animaciones
		matrices.translate((slim ? 0.5f : 1.0f) / 16f, Y_PX / 16f, 0f);
		float s = armored ? ARMOR_SCALE : 1f;
		matrices.scale((slim ? 0.78f : 1f) * s, 1f, s);

		MinecraftClient.getInstance().getItemRenderer().renderItem(
				RING, ModelTransformationMode.FIXED, light, OverlayTexture.DEFAULT_UV,
				matrices, vertexConsumers, player.getWorld(), player.getId());
		matrices.pop();
	}
}
