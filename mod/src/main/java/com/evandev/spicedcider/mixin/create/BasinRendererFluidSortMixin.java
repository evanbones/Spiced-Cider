package com.evandev.spicedcider.mixin.create;

import com.evandev.spicedcider.client.render.LateTranslucentFluidBuffer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.createmod.catnip.render.FluidRenderHelper;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.content.processing.basin.BasinRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.evandev.spicedcider.client.mixing.BasinStirClient;
import com.evandev.spicedcider.compat.create.BasinCastRenderer;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.evandev.spicedcider.config.SpicedCiderConfig;

@IfModLoaded("create")
@Mixin(BasinRenderer.class)
public class BasinRendererFluidSortMixin {
    @ModifyExpressionValue(method = "renderFluids", at = @At(value = "CONSTANT", args = "floatValue=2000.0F"))
    private float spicedcider$fullAtOneBucket(float capacity, @Local(argsOnly = true) BasinBlockEntity basin) {
        return BasinCastRenderer.shownCapacity(basin);
    }

    @WrapOperation(method = "renderFluids", at = @At(value = "INVOKE", target = "Lnet/createmod/catnip/render/FluidRenderHelper;renderFluidBox(Ljava/lang/Object;FFFFFFLnet/minecraft/client/renderer/MultiBufferSource;Lcom/mojang/blaze3d/vertex/PoseStack;IZZ)V"))
    private void spicedcider$drawAfterItems(FluidRenderHelper helper, Object fluid, float xMin, float yMin, float zMin, float xMax, float yMax, float zMax, MultiBufferSource buffer, PoseStack ms, int light, boolean renderBottom, boolean invertGasses, Operation<Void> original) {
        original.call(helper, fluid, xMin, yMin, zMin, xMax, yMax, zMax, LateTranslucentFluidBuffer.forFluid(buffer, fluid), ms, light, renderBottom, invertGasses);
    }

    @Inject(method = "renderFluids", at = @At("HEAD"))
    private void spicedcider$spoonBeforeFluid(BasinBlockEntity basin, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay, CallbackInfoReturnable<Float> cir) {
        BasinStirClient.renderIn(basin.getBlockPos(), partialTicks, ms, buffer, light);
    }
}
