package com.evandev.spicedcider.mixin.piglinproliferation;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("piglinproliferation")
@Mixin(targets = "tallestred.piglinproliferation.client.renderers.layers.PiglinClothingRenderLayer", remap = false)
public class ClothingLayerBabyMixin {

    @WrapMethod(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/monster/ZombifiedPiglin;FFFFFF)V")
    private void spicedcider$skipBabies(PoseStack poseStack, MultiBufferSource buffer, int light, ZombifiedPiglin piglin, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, Operation<Void> original) {
        if (piglin.isBaby()) return;
        original.call(poseStack, buffer, light, piglin, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
    }
}
