package com.evandev.spicedcider.client.handlantern;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class HandLanternClient {
    private static Boolean dynamicLights;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        if (dynamicLights == null) dynamicLights = ModList.get().isLoaded("lambdynlights");
        if (!dynamicLights) return;
        Minecraft minecraft = Minecraft.getInstance();
        try {
            if (minecraft.level == null) {
                HandLanternLights.clear();
            } else if (!minecraft.isPaused()) {
                HandLanternLights.tick(minecraft.level);
            }
        } catch (IllegalStateException e) {
            dynamicLights = false;
            SpicedCider.LOGGER.error("Hand lantern lights disabled", e);
        }
    }

    @SubscribeEvent
    public static void onRenderFrame(RenderFrameEvent.Pre event) {
        if (dynamicLights == null || !dynamicLights) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.isPaused()) return;
        HandLanternLights.frame(event.getPartialTick().getGameTimeDeltaPartialTick(false));
    }
}
