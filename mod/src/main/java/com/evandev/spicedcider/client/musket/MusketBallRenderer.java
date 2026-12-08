package com.evandev.spicedcider.client.musket;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.item.musket.MusketBallEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class MusketBallRenderer extends EntityRenderer<MusketBallEntity> {
    private static final ResourceLocation LEAD = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "textures/entity/musket_ball/lead.png");
    private static final ResourceLocation RUBBER = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "textures/entity/musket_ball/rubber.png");
    private static final ResourceLocation SILVER = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "textures/entity/musket_ball/silver.png");
    private static final ResourceLocation FIRE = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "textures/entity/musket_ball/fire.png");

    public MusketBallRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(MusketBallEntity ball) {
        if (ball.isOnFire()) return FIRE;
        return switch (ball.ammo()) {
            case RUBBER -> RUBBER;
            case SILVER -> SILVER;
            default -> LEAD;
        };
    }

    @Override
    public void render(MusketBallEntity ball, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        if (ball.isFirstTick()) return;
        poseStack.pushPose();
        poseStack.scale(0.1F, 0.1F, 0.1F);
        poseStack.mulPose(entityRenderDispatcher.cameraOrientation());
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        PoseStack.Pose pose = poseStack.last();
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(ball)));
        vertex(consumer, pose, -1.0F, -1.0F, 0.0F, 1.0F, light);
        vertex(consumer, pose, 1.0F, -1.0F, 1.0F, 1.0F, light);
        vertex(consumer, pose, 1.0F, 1.0F, 1.0F, 0.0F, light);
        vertex(consumer, pose, -1.0F, 1.0F, 0.0F, 0.0F, light);
        poseStack.popPose();
        super.render(ball, yaw, partialTick, poseStack, buffers, light);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float u, float v, int light) {
        consumer.addVertex(pose, x, y, 0.0F).setColor(255, 255, 255, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
