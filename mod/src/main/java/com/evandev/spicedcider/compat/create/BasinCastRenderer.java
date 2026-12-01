package com.evandev.spicedcider.compat.create;

import com.evandev.spicedcider.client.renderer.CoolingItemBuffer;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.content.casting.BasinCastState;
import com.evandev.spicedcider.content.casting.BasinCastingRecipe;
import com.evandev.spicedcider.registry.ModAttachments;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.Map;
import java.util.WeakHashMap;

public class BasinCastRenderer {
    private static final float FLOOR = 2.0F;
    private static final float INNER = 12.0F;
    private static final float WALL = 2.0F;
    private static final float CHASE_PER_TICK = 0.25F;
    private static final Map<BasinBlockEntity, ShownFill> SHOWN_FILL = new WeakHashMap<>();

    public static boolean isCasting(BasinBlockEntity basin) {
        return !BasinCastSync.finished(basin).isEmpty() || !basin.getData(ModAttachments.BASIN_CAST).isEmpty();
    }

    public static void render(BasinBlockEntity basin, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        Level level = basin.getLevel();
        if (level == null) return;
        ItemStack finished = BasinCastSync.finished(basin);
        if (!finished.isEmpty()) {
            SHOWN_FILL.remove(basin);
            block(poseStack, buffers, finished, light, 255, 0, basin);
            return;
        }
        BasinCastState state = basin.getData(ModAttachments.BASIN_CAST);
        if (state.isEmpty()) {
            ShownFill shown = SHOWN_FILL.get(basin);
            if (shown == null) return;
            float units = shownUnits(basin, shown.fluid, 0.0F, partialTick);
            if (units <= 0.0F) {
                SHOWN_FILL.remove(basin);
                return;
            }
            surface(poseStack, buffers, shown.fluid, height(units, shown.capacity), light, 255);
            return;
        }
        RecipeHolder<BasinCastingRecipe> recipe = BasinCasting.find(level, state.fluid());
        if (recipe == null) return;
        float units = shownUnits(basin, state.fluid(), state.fluid().getAmount(), partialTick);
        SHOWN_FILL.get(basin).capacity = recipe.value().amount();
        float cooling = state.fluid().getAmount() < recipe.value().amount() ? 0.0F : Math.min(1.0F, BasinCastSync.coolingTicks(basin, state, partialTick) / recipe.value().time());
        int blockAlpha = Math.round(255.0F * cooling);
        int fluidAlpha = cooling > 0.25F ? Math.round(255.0F * (1.0F - (cooling - 0.25F) / 0.75F)) : 255;
        if (blockAlpha > 0) block(poseStack, buffers, recipe.value().result(), light, blockAlpha, fluidAlpha, basin);
        if (fluidAlpha > 0) surface(poseStack, buffers, state.fluid(), height(units, recipe.value().amount()), light, fluidAlpha);
    }

    public static float shownCapacity(BasinBlockEntity basin) {
        Level level = basin.getLevel();
        SmartFluidTankBehaviour input = basin.getBehaviour(SmartFluidTankBehaviour.INPUT);
        if (level != null && input != null) {
            for (SmartFluidTankBehaviour.TankSegment tank : input.getTanks()) {
                FluidStack fluid = tank.getRenderedFluid();
                if (fluid.isEmpty()) continue;
                RecipeHolder<BasinCastingRecipe> recipe = BasinCasting.find(level, fluid);
                if (recipe != null) return recipe.value().amount();
            }
        }
        return SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.fullerBasinFluids, false) ? 1000.0F : 2000.0F;
    }

    private static float height(float units, float capacity) {
        float level = Math.min(1.0F, units / capacity);
        return FLOOR + INNER * (1.0F - (1.0F - level) * (1.0F - level));
    }

    private static float shownUnits(BasinBlockEntity basin, FluidStack fluid, float target, float partialTick) {
        long now = System.nanoTime();
        ShownFill shown = SHOWN_FILL.computeIfAbsent(basin, b -> new ShownFill(now, basin.getTotalFluidUnits(partialTick)));
        shown.fluid = fluid;
        float ticks = Math.min(20.0F, (now - shown.time) / 50_000_000.0F);
        shown.time = now;
        shown.value += (target - shown.value) * (1.0F - (float) Math.pow(1.0F - CHASE_PER_TICK, ticks));
        if (Math.abs(target - shown.value) < 1.0F) shown.value = target;
        return shown.value;
    }

    private static void block(PoseStack poseStack, MultiBufferSource buffers, ItemStack stack, int light, int alpha, int heat, BasinBlockEntity basin) {
        poseStack.pushPose();
        poseStack.translate(0.5F, (FLOOR + INNER / 2.0F) / 16.0F, 0.5F);
        poseStack.scale(1.5F, 1.5F, 1.5F);
        MultiBufferSource target = alpha < 255 || heat > 0 ? new CoolingItemBuffer(buffers, alpha, heat) : buffers;
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY,
                poseStack, target, basin.getLevel(), (int) basin.getBlockPos().asLong());
        poseStack.popPose();
    }

    private static void surface(PoseStack poseStack, MultiBufferSource buffers, FluidStack fluid, float height, int light, int alpha) {
        IClientFluidTypeExtensions extensions = IClientFluidTypeExtensions.of(fluid.getFluid());
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(extensions.getStillTexture(fluid));
        int color = (alpha << 24) | (extensions.getTintColor(fluid) & 0xFFFFFF);
        int glow = Math.round(fluid.getFluid().getFluidType().getLightLevel(fluid) * alpha / 255.0F);
        int packed = LightTexture.pack(Math.max(LightTexture.block(light), glow), LightTexture.sky(light));
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS));
        PoseStack.Pose pose = poseStack.last();
        float min = WALL / 16.0F;
        float max = (16.0F - WALL) / 16.0F;
        float y = height / 16.0F;
        float u0 = sprite.getU(min);
        float u1 = sprite.getU(max);
        float v0 = sprite.getV(min);
        float v1 = sprite.getV(max);
        vertex(consumer, pose, min, y, min, u0, v0, color, packed);
        vertex(consumer, pose, min, y, max, u0, v1, color, packed);
        vertex(consumer, pose, max, y, max, u1, v1, color, packed);
        vertex(consumer, pose, max, y, min, u1, v0, color, packed);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z, float u, float v, int color, int light) {
        consumer.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 1, 0);
    }

    private static class ShownFill {
        private float value;
        private long time;
        private FluidStack fluid = FluidStack.EMPTY;
        private float capacity = 2000.0F;

        private ShownFill(long time, float value) {
            this.time = time;
            this.value = value;
        }
    }
}
