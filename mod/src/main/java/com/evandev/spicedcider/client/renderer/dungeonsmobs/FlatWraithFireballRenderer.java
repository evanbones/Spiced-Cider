package com.evandev.spicedcider.client.renderer.dungeonsmobs;

import com.evandev.spicedcider.entities.dungeonsmobs.WraithFireball;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class FlatWraithFireballRenderer extends EntityRenderer<WraithFireball> {
    private static final RenderType RENDER_TYPE = RenderType.entityCutoutNoCull(WraithFireballRenderers.FLAT_TEXTURE);

    public FlatWraithFireballRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected int getBlockLightLevel(WraithFireball entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void render(WraithFireball entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0F, entity.getBbHeight() / 2.0F, 0.0F);
        poseStack.scale(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        PoseStack.Pose pose = poseStack.last();
        VertexConsumer consumer = buffer.getBuffer(RENDER_TYPE);
        vertex(consumer, pose, packedLight, -0.5F, -0.5F, 0, 1);
        vertex(consumer, pose, packedLight, 0.5F, -0.5F, 1, 1);
        vertex(consumer, pose, packedLight, 0.5F, 0.5F, 1, 0);
        vertex(consumer, pose, packedLight, -0.5F, 0.5F, 0, 0);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, int light, float x, float y, int u, int v) {
        consumer.addVertex(pose, x, y, 0.0F)
                .setColor(-1)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(WraithFireball entity) {
        return WraithFireballRenderers.FLAT_TEXTURE;
    }
}
