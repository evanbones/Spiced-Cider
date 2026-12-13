package com.evandev.spicedcider.client.meteor;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.entity.MeteorEntity;
import com.evandev.spicedcider.content.item.MeteorWandItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class MeteorLandingPreview {
    private static final ResourceLocation EDGE = texture("edge");
    private static final ResourceLocation PULSE = texture("pulse");
    private static final ResourceLocation CENTER = texture("center");
    private static final int PULSES = 3;
    private static final float PULSE_SECONDS = 1.5F;

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "textures/misc/meteor_preview/" + name + ".png");
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null) return;
        if (!(player.getMainHandItem().getItem() instanceof MeteorWandItem) && !(player.getOffhandItem().getItem() instanceof MeteorWandItem)) return;
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        BlockHitResult hit = MeteorWandItem.target(player, partialTick);
        if (hit == null) return;

        BlockPos surface = hit.getBlockPos().relative(hit.getDirection());
        var camera = event.getCamera().getPosition();
        float time = (player.tickCount + partialTick) / 20.0F;
        float radius = (float) MeteorEntity.CRATER_RADIUS + 0.25F;

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(surface.getX() - camera.x, surface.getY() + 0.03 - camera.y, surface.getZ() - camera.z);
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();

        float throb = 0.75F + 0.25F * Mth.sin(time * 5.0F);
        sprite(buffers, pose, EDGE, radius, 0.0F, 1.0F, 0.42F, 0.1F, throb);
        for (int i = 0; i < PULSES; i++) {
            float progress = (time / PULSE_SECONDS + i / (float) PULSES) % 1.0F;
            float alpha = Math.min(1.0F, progress * 4.0F) * (1.0F - progress);
            sprite(buffers, pose, PULSE, radius * progress, 0.005F, 1.0F, 0.68F, 0.2F, alpha);
        }
        float spin = time * 40.0F;
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(spin));
        sprite(buffers, pose, CENTER, 1.0F, 0.01F, 1.0F, 0.3F, 0.08F, throb);
        pose.popPose();
        buffers.endBatch();
        pose.popPose();
    }

    private static void sprite(MultiBufferSource buffers, PoseStack pose, ResourceLocation texture, float halfSize, float lift, float r, float g, float b, float a) {
        if (halfSize < 0.05F || a <= 0.01F) return;
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucentEmissive(texture));
        PoseStack.Pose last = pose.last();
        vertex(buffer, last, -halfSize, lift, -halfSize, 0.0F, 0.0F, r, g, b, a);
        vertex(buffer, last, -halfSize, lift, halfSize, 0.0F, 1.0F, r, g, b, a);
        vertex(buffer, last, halfSize, lift, halfSize, 1.0F, 1.0F, r, g, b, a);
        vertex(buffer, last, halfSize, lift, -halfSize, 1.0F, 0.0F, r, g, b, a);
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float z, float u, float v, float r, float g, float b, float a) {
        buffer.addVertex(pose, x, y, z).setColor(r, g, b, a).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
