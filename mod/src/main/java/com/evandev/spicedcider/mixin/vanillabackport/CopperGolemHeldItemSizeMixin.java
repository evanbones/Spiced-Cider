package com.evandev.spicedcider.mixin.vanillabackport;

import com.blackgear.vanillabackport.client.level.model.entity.CopperGolemModel;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("vanillabackport")
@Mixin(CopperGolemModel.class)
public class CopperGolemHeldItemSizeMixin {

    @WrapOperation(method = "translateToHand", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"))
    private void spicedcider$keepCarriedSize(PoseStack poseStack, float x, float y, float z, Operation<Void> original) {
    }

    @WrapOperation(method = "translateToHand", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 1))
    private void spicedcider$keepHandPosition(PoseStack poseStack, float x, float y, float z, Operation<Void> original) {
        original.call(poseStack, x * 0.55F, y * 0.55F, z * 0.55F);
    }
}
