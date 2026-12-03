package com.evandev.spicedcider.mixin.windfx;

import com.evandev.spicedcider.client.windfx.WindFx;
import com.evandev.spicedcider.client.windfx.banner.BannerWind;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BannerRenderer.class)
public abstract class BannerRendererWindMixin {
    @WrapOperation(method = "render(Lnet/minecraft/world/level/block/entity/BannerBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/model/geom/ModelPart;xRot:F", opcode = Opcodes.PUTFIELD))
    private void spicedcider$windFlag(ModelPart part, float value, Operation<Void> original,
                                      @Local(argsOnly = true) BannerBlockEntity banner, @Local(argsOnly = true) float partialTick) {
        original.call(part, value);
        part.yRot = 0.0F;
        part.zRot = 0.0F;
        if (WindFx.bannersEnabled()) BannerWind.apply(banner, partialTick, part);
    }

    @WrapOperation(method = "render(Lnet/minecraft/world/level/block/entity/BannerBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/blockentity/BannerRenderer;renderPatterns(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/model/geom/ModelPart;Lnet/minecraft/client/resources/model/Material;ZLnet/minecraft/world/item/DyeColor;Lnet/minecraft/world/level/block/entity/BannerPatternLayers;)V"))
    private void spicedcider$restFlag(PoseStack poseStack, MultiBufferSource buffers, int light, int overlay, ModelPart flag,
                                      Material material, boolean banner, DyeColor color, BannerPatternLayers patterns, Operation<Void> original) {
        original.call(poseStack, buffers, light, overlay, flag, material, banner, color, patterns);
        flag.yRot = 0.0F;
        flag.zRot = 0.0F;
    }
}
