package com.evandev.spicedcider.mixin.minecraft.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(HorseModel.class)
public class HorseModelArmorInflateMixin {
    @ModifyExpressionValue(method = "createBodyMesh", at = @At(value = "NEW", target = "(F)Lnet/minecraft/client/model/geom/builders/CubeDeformation;"))
    private static CubeDeformation spicedcider$inflateFixedParts(CubeDeformation fixed, @Local(argsOnly = true) CubeDeformation deformation) {
        if (deformation == CubeDeformation.NONE) return fixed;
        CubeDeformationAccessor grow = (CubeDeformationAccessor) deformation;
        return fixed.extend(grow.spicedcider$growX(), grow.spicedcider$growY(), grow.spicedcider$growZ());
    }
}
