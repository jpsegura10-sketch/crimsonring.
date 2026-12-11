package com.crimsonring.client.render;

import com.crimsonring.CrimsonRing;
import com.crimsonring.client.ClientState;
import net.minecraft.client.model.*;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;

/**
 * Cuando la espada está invocada SIN la armadura completa, solo aparece el antebrazo y la mano
 * blindados del brazo que sostiene la espada.
 */
public class PartialArmorFeatureRenderer
		extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

	public static final EntityModelLayer LAYER =
			new EntityModelLayer(Identifier.of(CrimsonRing.MOD_ID, "forearm_armor"), "main");
	private static final Identifier TEXTURE =
			Identifier.of(CrimsonRing.MOD_ID, "textures/models/armor/crimson_layer_1.png");

	private final ModelPart rightPart;
	private final ModelPart leftPart;

	public PartialArmorFeatureRenderer(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context,
									   ModelPart root) {
		super(context);
		this.rightPart = root.getChild("right");
		this.leftPart = root.getChild("left");
	}

	public static TexturedModelData createModel() {
		ModelData data = new ModelData();
		ModelPartData root = data.getRoot();
		// uv(40, 22): las caras laterales usan las filas 26..31 de la textura del brazo (malla, banda y guantelete)
		root.addChild("right", ModelPartBuilder.create().uv(40, 22)
				.cuboid(-3.0f, 4.0f, -2.0f, 4.0f, 6.0f, 4.0f, new Dilation(0.8f)), ModelTransform.NONE);
		root.addChild("left", ModelPartBuilder.create().uv(40, 22).mirrored()
				.cuboid(-1.0f, 4.0f, -2.0f, 4.0f, 6.0f, 4.0f, new Dilation(0.8f)), ModelTransform.NONE);
		return TexturedModelData.of(data, 64, 32);
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
					   AbstractClientPlayerEntity player, float limbAngle, float limbDistance, float tickDelta,
					   float animationProgress, float headYaw, float headPitch) {
		if (player.isInvisible() || player.isSpectator()) return;
		if (!ClientState.swordActive(player.getUuid()) || ClientState.armorActive(player.getUuid())) return;

		boolean right = player.getMainArm() == Arm.RIGHT;
		matrices.push();
		(right ? getContextModel().rightArm : getContextModel().leftArm).rotate(matrices); // sigue la pose del brazo
		(right ? rightPart : leftPart).render(matrices,
				vertexConsumers.getBuffer(RenderLayer.getArmorCutoutNoCull(TEXTURE)), light, OverlayTexture.DEFAULT_UV);
		matrices.pop();
	}
}
