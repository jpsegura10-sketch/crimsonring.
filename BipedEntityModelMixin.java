package com.crimsonring.mixin.client;

import com.crimsonring.client.ClientAnim;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Animaciones de los brazos: alzar ambos al transformarse y llevar la mano a la espalda al sacar la espada. */
@Mixin(BipedEntityModel.class)
public abstract class BipedEntityModelMixin<T extends LivingEntity> {
	@Shadow @Final public ModelPart rightArm;
	@Shadow @Final public ModelPart leftArm;

	@Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
	private void crimsonring$poses(T entity, float limbAngle, float limbDistance, float age,
								   float headYaw, float headPitch, CallbackInfo ci) {
		if (!(entity instanceof PlayerEntity player)) return;

		// 1) Transformación: los dos brazos se alzan al cielo
		int remaining = ClientAnim.transformTicks(player.getUuid());
		if (remaining > 0) {
			int elapsed = ClientAnim.TRANSFORM_TICKS - remaining;
			float w = MathHelper.clamp(Math.min(elapsed / 6f, remaining / 8f), 0f, 1f);
			rightArm.pitch = MathHelper.lerp(w, rightArm.pitch, -2.7f);
			leftArm.pitch = MathHelper.lerp(w, leftArm.pitch, -2.7f);
			rightArm.roll = MathHelper.lerp(w, rightArm.roll, 0.35f);
			leftArm.roll = MathHelper.lerp(w, leftArm.roll, -0.35f);
			return;
		}

		// 2) Sacar la espada: la mano agarra la empuñadura sobre el hombro, se mantiene un instante
		//    y luego baja con un tajo hasta la pose normal
		float p = ClientAnim.drawProgress(player.getUuid());
		if (p >= 0f && p < 1f) {
			boolean right = player.getMainArm() == Arm.RIGHT;
			ModelPart arm = right ? rightArm : leftArm;
			float hold = 0.3f;
			float q = p < hold ? 0f : (p - hold) / (1f - hold);
			float e = MathHelper.sin(q * (float) Math.PI / 2f);
			arm.pitch = MathHelper.lerp(e, -2.95f, arm.pitch);
			arm.yaw = MathHelper.lerp(e, right ? -0.15f : 0.15f, arm.yaw);
			arm.roll = MathHelper.lerp(e, right ? 0.35f : -0.35f, arm.roll);
		}
	}
}
