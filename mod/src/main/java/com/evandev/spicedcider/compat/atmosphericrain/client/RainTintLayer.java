package com.evandev.spicedcider.compat.atmosphericrain.client;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.vykket.atmosphericrain.RainOverlayClient;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class RainTintLayer {
    @SubscribeEvent
    public static void register(RegisterGuiLayersEvent event) {
        if (!ModList.get().isLoaded("atmosphericrain")) return;
        event.registerBelowAll(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "rain_tint"), Tint::render);
    }

    private static class Tint {
        private static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
            if (Minecraft.getInstance().player == null) return;
            float strength = RainOverlayClient.getStrength();
            if (strength <= 0.001F) return;
            int alpha = (int) (strength * 160.0F);
            graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), alpha << 24 | 0x7FA8FF);
        }
    }
}
