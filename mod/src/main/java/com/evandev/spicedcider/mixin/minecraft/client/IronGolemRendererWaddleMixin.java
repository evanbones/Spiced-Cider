package com.evandev.spicedcider.mixin.minecraft.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.IronGolemRenderer;
import net.minecraft.world.entity.animal.IronGolem;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(IronGolemRenderer.class)
public abstract class IronGolemRendererWaddleMixin {

    @WrapOperation(method = "setupRotations(Lnet/minecraft/world/entity/animal/IronGolem;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/math/Axis;rotationDegrees(F)Lorg/joml/Quaternionf;"))
    private Quaternionf spicedcider$fadeWaddle(Axis axis, float degrees, Operation<Quaternionf> original,
                                              IronGolem golem, PoseStack poseStack, float bob, float yBodyRot, float partialTick, float scale) {
        return original.call(axis, degrees * Math.min(1.0F, golem.walkAnimation.speed(partialTick) * 5.0F));
    }
}
