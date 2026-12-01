package com.evandev.spicedcider.client.render;

import com.evandev.spicedcider.content.dyeing.DyedWater;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.createmod.catnip.render.PonderRenderTypes;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.neoforged.neoforge.fluids.FluidStack;

public record LateTranslucentFluidBuffer(MultiBufferSource delegate, float alpha, boolean tinted, int tint) implements MultiBufferSource {
    private static final float CLEAR_FLUID_ALPHA = 0.55F;
    private static final float DYED_FLUID_ALPHA = 0.85F;

    public static LateTranslucentFluidBuffer forFluid(MultiBufferSource delegate, Object fluid) {
        if (fluid instanceof FluidStack stack && DyedWater.isDyed(stack)) {
            return new LateTranslucentFluidBuffer(delegate, DYED_FLUID_ALPHA, true, DyedWater.color(stack));
        }
        boolean clear = fluid instanceof FluidStack stack && ItemBlockRenderTypes.getRenderLayer(stack.getFluid().defaultFluidState()) == RenderType.translucent();
        return new LateTranslucentFluidBuffer(delegate, clear ? CLEAR_FLUID_ALPHA : 1.0F, false, 0);
    }

    @Override
    public VertexConsumer getBuffer(RenderType type) {
        if (type != PonderRenderTypes.fluid()) return this.delegate.getBuffer(type);
        return new OverlayFilling(this.delegate.getBuffer(LateFluidRenderType.TYPE), this.alpha, this.tinted, this.tint);
    }

    private record OverlayFilling(VertexConsumer delegate, float alpha, boolean tinted, int tint) implements VertexConsumer {

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.delegate.addVertex(x, y, z);
            this.delegate.setOverlay(OverlayTexture.NO_OVERLAY);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            if (this.tinted) {
                this.delegate.setColor(this.tint >> 16 & 0xFF, this.tint >> 8 & 0xFF, this.tint & 0xFF, Math.round(alpha * this.alpha));
                return this;
            }
            this.delegate.setColor(red, green, blue, Math.round(alpha * this.alpha));
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            this.delegate.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            this.delegate.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            this.delegate.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            this.delegate.setNormal(x, y, z);
            return this;
        }
    }
}
