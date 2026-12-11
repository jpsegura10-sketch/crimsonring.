package com.crimsonring.mixin.client;

import com.crimsonring.client.ClientAnim;
import com.crimsonring.item.CrimsonSwordItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Poses del brazo: desenfundar la espada de la espalda y ataques con la espada. */
@Mixin(BipedEntityModel.class)
public abstract class BipedEntityModelMixin<T extends LivingEntity> {
	@Shadow @Final public ModelPart rightArm;
	@Shadow @Final public ModelPart leftArm;

	@Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
	private void crimsonring$poses(T entity, float limbAngle, float limbDistance, float age,
								   float headYaw, float headPitch, CallbackInfo ci) {
		if (!(entity instanceof PlayerEntity player)) return;

		boolean right = player.getMainArm() == Arm.RIGHT;
		ModelPart arm = right ? rightArm : leftArm;
		float sg = right ? 1f : -1f;

		float draw = ClientAnim.drawProgress(player.getUuid());
		if (draw >= 0f && draw < 1f) {
			ClientAnim.applyDraw(arm, draw, sg);
			return;
		}

		if (player.getMainHandStack().getItem() instanceof CrimsonSwordItem) {
			float delta = MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(false);
			float swing = player.getHandSwingProgress(delta);
			if (swing > 0f && swing < 1f) {
				ClientAnim.applySlash(arm, swing, ClientAnim.combo(player.getUuid()), sg);
			}
		}
	}
}
