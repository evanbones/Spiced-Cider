package com.evandev.spicedcider.compat.create.client;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.create.oven.BrickOvenBlock;
import com.evandev.spicedcider.compat.create.oven.BrickOvenBlockEntity;
import com.evandev.spicedcider.content.multiblock.CuboidBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;

public class BrickOvenRenderer extends SmartBlockEntityRenderer<BrickOvenBlockEntity> {
    private static final float SWING = 110.0F;
    private static final float THICKNESS = 1.0F / 16.0F;
    private static final int[][] DOORS = {{3, 6, 10, 7}, {7, 8, 18, 14}, {10, 12, 28, 24}};

    public BrickOvenRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(BrickOvenBlockEntity oven, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        Direction facing = oven.getBlockState().getValue(CuboidBlock.FACING);
        int lit = oven.getLevel() == null ? light : LevelRenderer.getLightColor(oven.getLevel(), oven.getBlockPos().relative(facing));
        super.renderSafe(oven, partialTick, poseStack, buffers, lit, overlay);
        if (!oven.cuboid().isController() || !oven.getBlockState().getValue(BrickOvenBlock.OPEN)) return;
        int width = oven.cuboid().width();
        int size = Math.min(width, oven.cuboid().height());
        int[] door = DOORS[size - 1];
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "block/brick_oven/front_" + size + (oven.getBlockState().getValue(CuboidBlock.LIT) ? "_lit" : "")));
        poseStack.pushPose();
        poseStack.translate(width / 2.0F, 0.0F, width / 2.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
        float left = (size * 8.0F - door[0]) / 16.0F;
        poseStack.translate(left, 0.0F, -width / 2.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-SWING * ease(oven.door(partialTick))));
        float w = door[2] / 16.0F;
        float y1 = size - door[1] / 16.0F;
        float y0 = y1 - door[3] / 16.0F;
        float scale = size * 16.0F;
        float u0 = sprite.getU(door[0] / scale);
        float u1 = sprite.getU((door[0] + door[2]) / scale);
        float v0 = sprite.getV(door[1] / scale);
        float v1 = sprite.getV((door[1] + door[3]) / scale);
        float edgeU = sprite.getU((door[0] + 1) / scale);
        float edgeV = sprite.getV((door[1] + 1) / scale);
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS));
        PoseStack.Pose pose = poseStack.last();
        float front = -THICKNESS;
        quad(consumer, pose, lit, 0, 0, -1, 0, y1, front, u0, v0, 0, y0, front, u0, v1, -w, y0, front, u1, v1, -w, y1, front, u1, v0);
        quad(consumer, pose, lit, 0, 0, 1, -w, y1, 0, u1, v0, -w, y0, 0, u1, v1, 0, y0, 0, u0, v1, 0, y1, 0, u0, v0);
        quad(consumer, pose, lit, -1, 0, 0, -w, y1, front, edgeU, v0, -w, y0, front, edgeU, v1, -w, y0, 0, u0, v1, -w, y1, 0, u0, v0);
        quad(consumer, pose, lit, 1, 0, 0, 0, y1, 0, u0, v0, 0, y0, 0, u0, v1, 0, y0, front, edgeU, v1, 0, y1, front, edgeU, v0);
        quad(consumer, pose, lit, 0, 1, 0, 0, y1, 0, u0, v0, 0, y1, front, u0, edgeV, -w, y1, front, u1, edgeV, -w, y1, 0, u1, v0);
        quad(consumer, pose, lit, 0, -1, 0, 0, y0, front, u0, v0, 0, y0, 0, u0, edgeV, -w, y0, 0, u1, edgeV, -w, y0, front, u1, v0);
        poseStack.popPose();
    }

    private static float ease(float value) {
        return value * value * (3.0F - 2.0F * value);
    }

    private static void quad(VertexConsumer consumer, PoseStack.Pose pose, int light, float nx, float ny, float nz, float... data) {
        for (int i = 0; i < 20; i += 5) {
            consumer.addVertex(pose, data[i], data[i + 1], data[i + 2]).setColor(-1).setUv(data[i + 3], data[i + 4])
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        }
    }

    @Override
    public boolean shouldRenderOffScreen(BrickOvenBlockEntity oven) {
        return oven.cuboid().isController();
    }
}
