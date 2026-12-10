package com.crimsonring.client.render;

import com.crimsonring.client.ClientState;
import com.crimsonring.item.CrimsonSwordItem;
import com.crimsonring.item.ModItems;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;

/** Dibuja la espada en la espalda mientras está invocada pero no está en la mano. */
public class BackSwordFeatureRenderer
		extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

	// ---- Ajusta estos valores a tu gusto (posición/rotación/tamaño de la espada en la espalda) ----
	private static final float OFFSET_X = 0.0f;
	private static final float OFFSET_Y = 0.30f;  // más alto = más cerca del cuello (en el eje del modelo, + es hacia abajo)
	private static final float OFFSET_Z = 0.17f;  // distancia a la espalda
	private static final float ROLL = -40f;       // inclinación diagonal
	private static final float SCALE = 1.9f;
	// -------------------------------------------------------------------------------------------

	public BackSwordFeatureRenderer(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context) {
		super(context);
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
					   AbstractClientPlayerEntity player, float limbAngle, float limbDistance, float tickDelta,
					   float animationProgress, float headYaw, float headPitch) {
		if (player.isInvisible() || player.isSpectator()) return;
		if (!ClientState.swordActive(player.getUuid())) return;
		if (player.getMainHandStack().getItem() instanceof CrimsonSwordItem) return;
		if (player.getOffHandStack().getItem() instanceof CrimsonSwordItem) return;

		matrices.push();
		getContextModel().body.rotate(matrices);
		matrices.translate(OFFSET_X, OFFSET_Y, OFFSET_Z);
		matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180f)); // el render de entidades va invertido
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180f)); // que mire hacia afuera
		matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(ROLL));
		matrices.scale(SCALE, SCALE, SCALE);

		MinecraftClient.getInstance().getItemRenderer().renderItem(
				new ItemStack(ModItems.SWORD), ModelTransformationMode.FIXED, light, OverlayTexture.DEFAULT_UV,
				matrices, vertexConsumers, player.getWorld(), player.getId());
		matrices.pop();
	}
}
