package com.evandev.spicedcider.mixin.minecraft.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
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

    @WrapOperation(method = "createBodyMesh", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/geom/builders/CubeListBuilder;addBox(FFFFFF)Lnet/minecraft/client/model/geom/builders/CubeListBuilder;", ordinal = 0))
    private static CubeListBuilder spicedcider$inflateNeck(CubeListBuilder builder, float x, float y, float z, float width, float height, float depth, Operation<CubeListBuilder> original, @Local(argsOnly = true) CubeDeformation deformation) {
        if (deformation == CubeDeformation.NONE) return original.call(builder, x, y, z, width, height, depth);
        return builder.addBox(x, y, z, width, height, depth, deformation);
    }
}
