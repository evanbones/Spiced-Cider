package com.evandev.spicedcider.mixin.connectiblechains.client;

import com.evandev.connectiblechains.client.render.entity.state.ChainKnotEntityRenderState;
import com.evandev.spicedcider.compat.connectiblechains.client.ChainWindSway;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded(value = "connectiblechains", minVersion = "2.6.0", maxVersion = "2.6.99")
@Mixin(targets = "com.evandev.connectiblechains.client.render.entity.ChainKnotEntityRenderer", remap = false)
public abstract class ChainKnotRendererLegacyBuntingWindMixin {

    @WrapOperation(method = "renderBuntingsAlongChain", at = @At(value = "INVOKE", target = "Lcom/evandev/connectiblechains/client/SupplementariesCompat;renderBunting(Lnet/minecraft/world/item/DyeColor;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/core/BlockPos;J)V"))
    private void spicedcider$swayBunting(DyeColor color, PoseStack poseStack, MultiBufferSource buffers, int light, BlockPos pos, long gameTime,
                                         Operation<Void> original, @Local(argsOnly = true) Vector3f chainVec,
                                         @Local(argsOnly = true) ChainKnotEntityRenderState.ChainData chainData,
                                         @Local(ordinal = 0) float x, @Local(ordinal = 1) float y) {
        float angle = ChainWindSway.angle(chainVec, chainData.startPos, x, y, ChainWindSway.BUNTING);
        if (angle != 0.0F) {
            poseStack.translate(-0.25F, 0.19F, 0.0F);
            poseStack.mulPose(Axis.XP.rotation(angle));
            poseStack.translate(0.25F, -0.19F, 0.0F);
        }
        original.call(color, poseStack, buffers, light, pos, gameTime);
    }
}
