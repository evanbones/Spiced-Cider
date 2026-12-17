package com.evandev.spicedcider.compat.supplementaries;

import com.evandev.spicedcider.compat.curios.CuriosCompat;
import com.evandev.spicedcider.networking.AmmoPouchShownPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Map;
import java.util.WeakHashMap;

public class AmmoPouchVisibility {
    private static final int INTERVAL = 5;
    private static final Map<ServerPlayer, Boolean> SENT = new WeakHashMap<>();

    public static void register() {
        NeoForge.EVENT_BUS.addListener(AmmoPouchVisibility::onTick);
        NeoForge.EVENT_BUS.addListener(AmmoPouchVisibility::onStartTracking);
        NeoForge.EVENT_BUS.addListener(AmmoPouchVisibility::onLogin);
        NeoForge.EVENT_BUS.addListener(AmmoPouchVisibility::onRespawn);
        NeoForge.EVENT_BUS.addListener(AmmoPouchVisibility::onDimensionChange);
    }

    public static boolean carried(Player player) {
        if (CuriosCompat.locate(player, AmmoPouchVisibility::isPouch) != null) return true;
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.items.size(); i++) {
            if (i != inventory.selected && isPouch(inventory.items.get(i))) return true;
        }
        return false;
    }

    private static boolean isPouch(ItemStack stack) {
        return stack.getItem() instanceof AmmoPouchItem;
    }

    private static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % INTERVAL != 0) return;
        boolean shown = carried(player);
        Boolean last = SENT.get(player);
        if (last != null && last == shown) return;
        SENT.put(player, shown);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new AmmoPouchShownPayload(player.getId(), shown));
    }

    private static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            PacketDistributor.sendToPlayer(viewer, new AmmoPouchShownPayload(target.getId(), carried(target)));
        }
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        resend(event.getEntity());
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        resend(event.getEntity());
    }

    private static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        resend(event.getEntity());
    }

    private static void resend(Player player) {
        if (player instanceof ServerPlayer serverPlayer) SENT.remove(serverPlayer);
    }
}
