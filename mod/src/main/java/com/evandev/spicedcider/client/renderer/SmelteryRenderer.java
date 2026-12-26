package com.evandev.spicedcider.client.renderer;

import com.evandev.spicedcider.content.casting.smeltery.SmelteryBlock;
import com.evandev.spicedcider.content.casting.smeltery.SmelteryBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

public class SmelteryRenderer implements BlockEntityRenderer<SmelteryBlockEntity> {
    private static final float OUT = 0.2F / 16.0F;
    private static final int[][][] WINDOWS = {
            {{4, 4, 5, 9}, {5, 3, 6, 9}, {6, 3, 7, 4}, {7, 4, 8, 9}, {8, 3, 9, 9}, {9, 3, 10, 4}, {10, 4, 12, 9}},
            {{10, 11, 11, 16}, {10, 16, 12, 17}, {11, 10, 12, 16}, {13, 9, 15, 16}, {13, 16, 15, 17}, {17, 9, 19, 16}, {17, 16, 19, 17}, {20, 10, 21, 16}, {20, 16, 22, 17}, {21, 11, 22, 16}},
            {{13, 16, 16, 27}, {14, 15, 15, 16}, {15, 14, 16, 16}, {16, 13, 17, 16}, {16, 16, 17, 27}, {19, 11, 23, 16}, {19, 16, 23, 27}, {25, 11, 29, 16}, {25, 16, 29, 27}, {31, 13, 32, 16}, {31, 16, 32, 27}, {32, 14, 33, 16}, {32, 16, 35, 27}, {33, 15, 34, 16}}
    };
    private static final int[][][] GRATES = {
            {{5, 5, 11, 6}, {5, 8, 11, 9}, {5, 11, 11, 12}},
            {{11, 11, 16, 12}, {11, 14, 16, 15}, {11, 17, 16, 18}, {11, 20, 16, 21}, {16, 11, 21, 12}, {16, 14, 21, 15}, {16, 17, 21, 18}, {16, 20, 21, 21}},
            {{15, 15, 16, 16}, {15, 18, 16, 19}, {15, 21, 16, 22}, {15, 24, 16, 25}, {15, 27, 16, 28}, {15, 30, 16, 31}, {15, 33, 16, 34}, {16, 15, 32, 16}, {16, 18, 32, 19}, {16, 21, 32, 22}, {16, 24, 32, 25}, {16, 27, 32, 28}, {16, 30, 32, 31}, {16, 33, 32, 34}, {32, 15, 33, 16}, {32, 18, 33, 19}, {32, 21, 33, 22}, {32, 24, 33, 25}, {32, 27, 33, 28}, {32, 30, 33, 31}, {32, 33, 33, 34}}
    };

    public SmelteryRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(SmelteryBlockEntity smeltery, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        if (!smeltery.cuboid().isController()) return;
        List<FluidStack> metals = smeltery.getMetals();
        FluidStack fuel = smeltery.getFuel();
        if (metals.isEmpty() && fuel.isEmpty()) return;
        int width = smeltery.cuboid().width();
        int height = smeltery.cuboid().height();
        int size = Math.min(width, height);
        Direction facing = smeltery.getBlockState().getValue(SmelteryBlock.FACING);
        poseStack.pushPose();
        poseStack.translate(width / 2.0F, 0.0F, width / 2.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
        layers(metals, smeltery.metalCapacity(), WINDOWS[size - 1], size, width, poseStack, buffers, lightAt(smeltery, facing, light));
        poseStack.popPose();
        if (fuel.isEmpty()) return;

        poseStack.pushPose();
        poseStack.translate(width / 2.0F, height, width / 2.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        poseStack.translate(0.0F, -width / 2.0F, width / 2.0F);
        int top = smeltery.getLevel() == null ? light : LevelRenderer.getLightColor(smeltery.getLevel(), smeltery.getBlockPos().above(height));
        float shade = 0.4F + 0.6F * Math.min(1.0F, (float) fuel.getAmount() / smeltery.fuelCapacity());
        for (int[] slit : GRATES[width - 1]) {
            pane(poseStack, buffers, fuel, slit[0], slit[1], slit[2], slit[3], width, width, top, shade);
        }
        poseStack.popPose();
    }

    private static int lightAt(SmelteryBlockEntity smeltery, Direction side, int light) {
        if (smeltery.getLevel() == null) return light;
        BlockPos outside = smeltery.getBlockPos().relative(side, side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? smeltery.cuboid().width() : 1);
        return LevelRenderer.getLightColor(smeltery.getLevel(), outside);
    }

    private static void layers(List<FluidStack> fluids, int capacity, int[][] openings, int size, int width, PoseStack poseStack, MultiBufferSource buffers, int light) {
        float highest = Float.MAX_VALUE;
        float lowest = 0.0F;
        for (int[] opening : openings) {
            highest = Math.min(highest, opening[1]);
            lowest = Math.max(lowest, opening[3]);
        }
        int amount = 0;
        float bottom = lowest;
        for (FluidStack fluid : fluids) {
            amount += fluid.getAmount();
            float top = lowest - (lowest - highest) * Math.min(1.0F, (float) amount / capacity);
            for (int[] opening : openings) {
                float y0 = Math.max(top, opening[1]);
                float y1 = Math.min(bottom, opening[3]);
                if (y1 - y0 > 0.01F) pane(poseStack, buffers, fluid, opening[0], y0, opening[2], y1, size, width, light, 1.0F);
            }
            bottom = top;
        }
    }

    private static void pane(PoseStack poseStack, MultiBufferSource buffers, FluidStack fluid, float left, float top, float right, float bottom, int size, int width, int light, float shade) {
        IClientFluidTypeExtensions extensions = IClientFluidTypeExtensions.of(fluid.getFluid());
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(extensions.getStillTexture(fluid));
        int tint = extensions.getTintColor(fluid);
        int color = 0xFF000000 | (int) ((tint >> 16 & 0xFF) * shade) << 16 | (int) ((tint >> 8 & 0xFF) * shade) << 8 | (int) ((tint & 0xFF) * shade);
        int glow = fluid.getFluid().getFluidType().getLightLevel(fluid);
        int packed = LightTexture.pack(Math.max(LightTexture.block(light), glow), LightTexture.sky(light));
        float x0 = (size * 8.0F - left) / 16.0F;
        float x1 = (size * 8.0F - right) / 16.0F;
        float y0 = size - top / 16.0F;
        float y1 = size - bottom / 16.0F;
        float z = -width / 2.0F - OUT;
        float cellX = (float) Math.floor(left / 16.0F) * 16.0F;
        float cellY = (float) Math.floor(top / 16.0F) * 16.0F;
        float u0 = sprite.getU((left - cellX) / 16.0F);
        float u1 = sprite.getU((right - cellX) / 16.0F);
        float v0 = sprite.getV((top - cellY) / 16.0F);
        float v1 = sprite.getV((bottom - cellY) / 16.0F);
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS));
        PoseStack.Pose pose = poseStack.last();
        vertex(consumer, pose, x0, y0, z, u0, v0, color, packed);
        vertex(consumer, pose, x0, y1, z, u0, v1, color, packed);
        vertex(consumer, pose, x1, y1, z, u1, v1, color, packed);
        vertex(consumer, pose, x1, y0, z, u1, v0, color, packed);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z, float u, float v, int color, int light) {
        consumer.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0.0F, 1.0F, 0.0F);
    }

    @Override
    public AABB getRenderBoundingBox(SmelteryBlockEntity smeltery) {
        return smeltery.cuboid().bounds(smeltery.getBlockPos()).inflate(0.1);
    }

    @Override
    public boolean shouldRenderOffScreen(SmelteryBlockEntity smeltery) {
        return smeltery.cuboid().isController();
    }
}
