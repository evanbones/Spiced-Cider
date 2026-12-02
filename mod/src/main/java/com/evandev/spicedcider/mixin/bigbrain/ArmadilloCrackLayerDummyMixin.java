package com.evandev.spicedcider.mixin.bigbrain;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("bigbrain")
@Mixin(targets = "tallestegg.bigbrain.client.renderers.layers.ArmadilloCrackLayer", remap = false)
public class ArmadilloCrackLayerDummyMixin {

    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/animal/armadillo/Armadillo;FFFFFF)V",
            at = @At("HEAD"), cancellable = true)
    private void spicedcider$noCracksOnDummies(PoseStack poseStack, MultiBufferSource buffer, int light, Armadillo armadillo,
                                               float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                                               float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (armadillo.level().getEntity(armadillo.getId()) != armadillo) ci.cancel();
    }
}
