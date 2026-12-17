package com.evandev.spicedcider.compat.reliablegliders;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class GliderClutchEvents {
    private static final boolean LOADED = ModList.get().isLoaded("reliable_gliders") && ModList.get().isLoaded("modest_meals");

    @EventBusSubscriber(modid = SpicedCider.MOD_ID)
    public static final class Common {
        @SubscribeEvent
        public static void onPlayerTick(PlayerTickEvent.Post event) {
            if (LOADED && event.getEntity() instanceof ServerPlayer player) GliderClutch.tickServer(player);
        }
    }

    @EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
    public static final class Client {
        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Pre event) {
            Minecraft minecraft = Minecraft.getInstance();
            if (!LOADED || minecraft.player == null || minecraft.isPaused() || !GliderClutch.enabled()) return;
            GliderClutch.tickLocal(minecraft.player, minecraft.options.keyJump.isDown());
            GliderClutch.steer(minecraft.player);
        }
    }
}
