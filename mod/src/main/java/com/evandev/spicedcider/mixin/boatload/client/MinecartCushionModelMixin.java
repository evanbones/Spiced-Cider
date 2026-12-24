package com.evandev.spicedcider.mixin.boatload.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.model.MinecartModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("boatload")
@IfModLoaded("entity_model_features")
@Mixin(value = MinecartModel.class, priority = 1500)
public class MinecartCushionModelMixin {

    @Inject(method = "createBodyLayer", at = @At("TAIL"))
    private static void spicedcider$emptyCushion(CallbackInfoReturnable<LayerDefinition> cir, @Local PartDefinition root) {
        root.addOrReplaceChild("cushion", CubeListBuilder.create(), PartPose.ZERO);
    }
}
