package com.evandev.spicedcider.mixin.boatload.client;

import com.evandev.spicedcider.compat.boatload.client.VehicleCushionRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.teamabnormals.boatload.core.other.util.BoatloadCushionUtil;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("boatload")
@IfModLoaded("entity_model_features")
@Mixin(BoatloadCushionUtil.class)
public class MinecartCushionRenderMixin {

    @Inject(method = "renderCushion", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$renderInMinecart(VehicleEntity vehicle, PoseStack poseStack, MultiBufferSource buffers, int light, EntityModel<?> model, CallbackInfo ci) {
        if (!(vehicle instanceof AbstractMinecart)) return;
        VehicleCushionRenderer.renderInMinecart(vehicle, poseStack, buffers, light);
        ci.cancel();
    }
}
