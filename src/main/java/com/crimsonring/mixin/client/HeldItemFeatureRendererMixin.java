package com.crimsonring.mixin.client;

import com.crimsonring.client.ClientAnim;
import com.crimsonring.item.CrimsonSwordItem;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Mientras la mano va hacia la empuñadura, la espada se ve solo en la espalda (no en la mano). */
@Mixin(HeldItemFeatureRenderer.class)
public abstract class HeldItemFeatureRendererMixin {
	@Inject(method = "renderItem", at = @At("HEAD"), cancellable = true, require = 0)
	private void crimsonring$hideWhileGrabbing(LivingEntity entity, ItemStack stack, ModelTransformationMode mode,
											   Arm arm, MatrixStack matrices, VertexConsumerProvider vertexConsumers,
											   int light, CallbackInfo ci) {
		if (stack.getItem() instanceof CrimsonSwordItem && ClientAnim.hideHeld(entity.getUuid())) {
			ci.cancel();
		}
	}
}
