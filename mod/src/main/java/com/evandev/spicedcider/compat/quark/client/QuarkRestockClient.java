package com.evandev.spicedcider.compat.quark.client;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.networking.QuarkRestockPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class QuarkRestockClient {

    @SubscribeEvent
    public static void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        sync();
    }

    public static void sync() {
        if (!ModList.get().isLoaded("quark") || Minecraft.getInstance().getConnection() == null) return;
        if (!Minecraft.getInstance().getConnection().hasChannel(QuarkRestockPayload.TYPE)) return;
        PacketDistributor.sendToServer(new QuarkRestockPayload(SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.quarkAutoRestock, true)));
    }
}
