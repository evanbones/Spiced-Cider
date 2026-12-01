package com.evandev.spicedcider.mixin.manuallabour;

import com.evandev.manual_labour.client.renderer.MortarRenderer;
import com.evandev.spicedcider.client.render.LateTranslucentFluidBuffer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.createmod.catnip.render.FluidRenderHelper;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("manual_labour")
@Mixin(MortarRenderer.class)
public class MortarRendererFluidMixin {

    @WrapOperation(method = "renderFluid", at = @At(value = "INVOKE", target = "Lnet/createmod/catnip/render/FluidRenderHelper;renderFluidBox(Ljava/lang/Object;FFFFFFLnet/minecraft/client/renderer/MultiBufferSource;Lcom/mojang/blaze3d/vertex/PoseStack;IZZ)V"))
    private void spicedcider$drawAfterItems(FluidRenderHelper helper, Object fluid, float xMin, float yMin, float zMin, float xMax, float yMax, float zMax, MultiBufferSource buffer, PoseStack ms, int light, boolean renderBottom, boolean invertGasses, Operation<Void> original) {
        original.call(helper, fluid, xMin, yMin, zMin, xMax, yMax, zMax, LateTranslucentFluidBuffer.forFluid(buffer, fluid), ms, light, renderBottom, invertGasses);
    }
}
