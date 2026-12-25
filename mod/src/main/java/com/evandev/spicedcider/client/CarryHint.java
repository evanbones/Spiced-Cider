package com.evandev.spicedcider.client;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.carryon.CarryOnCompat;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class CarryHint {
    private static final ResourceLocation ICON = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "hud/carry_hint");
    private static final int SIZE = 16;
    private static final int OFFSET = 8;

    private static boolean visible;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        visible = minecraft.player != null && minecraft.hitResult != null && !minecraft.player.isPassenger()
                && SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.carryHint, false)
                && CarryOnCompat.canPickUp(minecraft.player, minecraft.hitResult);
    }

    public static void render(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!visible || minecraft.options.hideGui || !minecraft.options.getCameraType().isFirstPerson()) return;
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        graphics.blitSprite(ICON, graphics.guiWidth() / 2 + OFFSET, graphics.guiHeight() / 2 - OFFSET, SIZE, SIZE);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }
}
