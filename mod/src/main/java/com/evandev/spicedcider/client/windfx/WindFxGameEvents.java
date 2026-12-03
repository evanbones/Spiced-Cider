package com.evandev.spicedcider.client.windfx;

import com.evandev.spicedcider.client.windfx.foliage.FoliageColumns;
import com.evandev.spicedcider.client.windfx.state.WindFxExposure;
import com.evandev.spicedcider.client.windfx.state.WindFxState;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;

public final class WindFxGameEvents {

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        WindFxState.tick(minecraft);
        WindFxExposure.tick(minecraft);
        FoliageColumns.tick(minecraft);
    }

    @SubscribeEvent
    public static void onChunkUnload(ChunkEvent.Unload event) {
        if (!event.getLevel().isClientSide()) return;
        FoliageColumns.onChunkUnloaded(event.getChunk().getPos());
        WindFxExposure.onChunkUnloaded(event.getChunk().getPos());
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        WindFx.reset();
    }
}
