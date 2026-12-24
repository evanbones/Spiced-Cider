package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.entities.vehicle.HitchedVehicle;
import com.evandev.spicedcider.entities.horse.HorseGait;
import com.evandev.spicedcider.entities.horse.HorseTilt;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererHorseLeanMixin {

    @Inject(method = "setupRotations", at = @At("TAIL"))
    private void spicedcider$tiltHorse(LivingEntity entity, PoseStack poseStack, float bob, float yBodyRot, float partialTick, float scale, CallbackInfo ci) {
        if (entity instanceof AbstractHorse horse && horse.isAlive() && HorseGait.isEnabled(horse)) HorseTilt.tiltHorse(poseStack, horse, partialTick);
    }

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0, shift = At.Shift.AFTER))
    private void spicedcider$tiltRider(LivingEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int light, CallbackInfo ci) {
        if (entity.getVehicle() instanceof AbstractHorse horse && horse.isAlive() && HorseGait.isEnabled(horse)) HorseTilt.tiltRider(poseStack, entity, horse, partialTick);
        if (entity.getVehicle() instanceof HitchedVehicle vehicle) HorseTilt.tiltSeated(poseStack, entity, vehicle, partialTick);
    }
}
