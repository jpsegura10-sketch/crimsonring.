package com.crimsonring.client.render;

import com.crimsonring.client.ClientAnim;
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

/**
 * Espada cruzada en la espalda: empuñadura sobre el hombro derecho y la punta hacia la cadera izquierda.
 * Si se ve mal en tu juego, ajusta solo las constantes de aquí abajo.
 */
public class BackSwordFeatureRenderer
		extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

	// ---------------- AJUSTES ----------------
	private static final float OFFSET_X = 0.0f;   // izquierda/derecha
	private static final float OFFSET_Y = 0.18f;  // más grande = más abajo
	private static final float OFFSET_Z = 0.20f;  // distancia a la espalda
	private static final float ROLL = 10f;        // sube/baja la inclinación (prueba -20, 0, 10, 20...)
	private static final float SCALE = 1.5f;      // tamaño
	// -----------------------------------------

	private static final ItemStack SWORD = new ItemStack(ModItems.SWORD);

	public BackSwordFeatureRenderer(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context) {
		super(context);
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
					   AbstractClientPlayerEntity player, float limbAngle, float limbDistance, float tickDelta,
					   float animationProgress, float headYaw, float headPitch) {
		if (player.isInvisible() || player.isSpectator()) return;
		if (!ClientState.swordActive(player.getUuid())) return;
		// En la mano solo se oculta la de la espalda cuando ya salió de la vaina (tras agarrarla)
		if (player.getMainHandStack().getItem() instanceof CrimsonSwordItem && !ClientAnim.hideHeld(player.getUuid())) return;
		if (player.getOffHandStack().getItem() instanceof CrimsonSwordItem) return;

		matrices.push();
		getContextModel().body.rotate(matrices);
		matrices.translate(OFFSET_X, OFFSET_Y, OFFSET_Z);
		matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(ROLL));
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180f)); // cancela el giro propio del modo FIXED
		matrices.scale(SCALE, SCALE, SCALE);

		MinecraftClient.getInstance().getItemRenderer().renderItem(
				SWORD, ModelTransformationMode.FIXED, light, OverlayTexture.DEFAULT_UV,
				matrices, vertexConsumers, player.getWorld(), player.getId());
		matrices.pop();
	}
}
