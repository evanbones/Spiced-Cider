package com.evandev.spicedcider.compat.quark;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class QuarkRestock {
    private static final Set<UUID> OPTED_OUT = ConcurrentHashMap.newKeySet();

    public static void set(Player player, boolean enabled) {
        if (enabled) OPTED_OUT.remove(player.getUUID());
        else OPTED_OUT.add(player.getUUID());
    }

    public static boolean optedOut(Player player) {
        return OPTED_OUT.contains(player.getUUID());
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        OPTED_OUT.remove(event.getEntity().getUUID());
    }
}
