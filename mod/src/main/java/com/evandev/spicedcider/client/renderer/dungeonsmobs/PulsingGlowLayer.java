package com.evandev.spicedcider.client.renderer.dungeonsmobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class PulsingGlowLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private final RenderType renderType;
    private final float speed;
    private final float amount;
    private final float minimum;

    public PulsingGlowLayer(RenderLayerParent<T, M> parent, ResourceLocation texture, float speed, float amount, float minimum) {
        super(parent);
        this.renderType = RenderType.eyes(texture);
        this.speed = speed;
        this.amount = amount;
        this.minimum = minimum;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isInvisible()) {
            return;
        }
        float glow = Mth.clamp(Math.max(this.minimum, Mth.cos(ageInTicks * this.speed) * this.amount), 0.0F, 1.0F);
        this.getParentModel().renderToBuffer(poseStack, buffer.getBuffer(this.renderType), 15728640, OverlayTexture.NO_OVERLAY,
                FastColor.ARGB32.colorFromFloat(1.0F, glow, glow, glow));
    }
}
