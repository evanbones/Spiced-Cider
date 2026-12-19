package com.evandev.spicedcider.mixin.emi.client;

import com.evandev.spicedcider.compat.bigwater.BigWaterFluidScale;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.fluids.FluidStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("emi")
@Mixin(targets = "dev.emi.emi.platform.neoforge.EmiAgnosNeoForge", remap = false)
public class EmiBigWaterFluidIconMixin {

    @WrapOperation(method = "renderFluidAgnos", at = @At(value = "INVOKE", target = "Ldev/emi/emi/EmiRenderHelper;drawTintedSprite(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;IIIIIII)V"))
    private void spicedcider$oneBlockOfBigWater(PoseStack matrices, TextureAtlasSprite sprite, int color, int x, int y, int xOff, int yOff, int width, int height, Operation<Void> original, @Local FluidStack fluid) {
        int scale = sprite == null || !ModList.get().isLoaded("bigwater") ? 1 : BigWaterFluidScale.of(fluid.getFluid());
        if (scale <= 1) {
            original.call(matrices, sprite, color, x, y, xOff, yOff, width, height);
            return;
        }
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, sprite.atlasLocation());
        RenderSystem.enableBlend();
        float r = (color >> 16 & 0xFF) / 256.0F;
        float g = (color >> 8 & 0xFF) / 256.0F;
        float b = (color & 0xFF) / 256.0F;
        float uSpan = (sprite.getU1() - sprite.getU0()) / scale;
        float vSpan = (sprite.getV1() - sprite.getV0()) / scale;
        float uMin = sprite.getU0() + uSpan / 16.0F * xOff;
        float vMin = sprite.getV0() + vSpan / 16.0F * yOff;
        float uMax = sprite.getU0() + uSpan / 16.0F * (xOff + width);
        float vMax = sprite.getV0() + vSpan / 16.0F * (yOff + height);
        Matrix4f pose = matrices.last().pose();
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        buffer.addVertex(pose, x, y + height, 1.0F).setColor(r, g, b, 1.0F).setUv(uMin, vMax);
        buffer.addVertex(pose, x + width, y + height, 1.0F).setColor(r, g, b, 1.0F).setUv(uMax, vMax);
        buffer.addVertex(pose, x + width, y, 1.0F).setColor(r, g, b, 1.0F).setUv(uMax, vMin);
        buffer.addVertex(pose, x, y, 1.0F).setColor(r, g, b, 1.0F).setUv(uMin, vMin);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
    }
}
