package com.evandev.spicedcider.mixin.create;

import com.evandev.spicedcider.compat.create.BellSwing;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.content.equipment.bell.AbstractBellBlockEntity;
import com.simibubi.create.content.equipment.bell.BellRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("create")
@Mixin(value = BellRenderer.class, remap = false)
public class BellRendererSwingBoostMixin {
    @WrapOperation(method = "renderSafe(Lcom/simibubi/create/content/equipment/bell/AbstractBellBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/equipment/bell/BellRenderer;getSwingAngle(F)F"))
    private float spicedcider$summedSwing(float ticks, Operation<Float> original, @Local(argsOnly = true) AbstractBellBlockEntity bell) {
        return ((BellSwing) bell).spicedcider$swingAngle(ticks - bell.ringingTicks, original.call(ticks));
    }
}
