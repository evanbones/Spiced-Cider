package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.entities.horse.HorseMotion;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererRiderMixin {

    @ModifyExpressionValue(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "CONSTANT", args = "floatValue=0.2F"))
    private float spicedcider$keepRiderAstride(float twist, @Local(argsOnly = true) LivingEntity rider) {
        return HorseMotion.isRealistic(rider.getVehicle()) ? 0.0F : twist;
    }
}
