package com.evandev.spicedcider.content.food.hunger;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.food.QuickFood;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class HungerEvents {
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && Hunger.enabled()) Hunger.tick(player);
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getNewDamage() > 0 && Hunger.enabled()) {
            Hunger.onDamage(player, event.getSource());
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (Hunger.enabled()) Hunger.sync(event.getEntity());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (Hunger.enabled()) Hunger.sync(event.getEntity());
    }

    @SubscribeEvent
    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (Hunger.enabled()) Hunger.sync(event.getEntity());
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.isWasDeath() || !Hunger.enabled()) return;
        HungerData old = Hunger.get(event.getOriginal());
        HungerData data = Hunger.get(event.getEntity());
        data.pips = old.pips;
        data.adrenaline = old.adrenaline;
        data.feeding = old.feeding;
    }

    @SubscribeEvent
    public static void onStartEating(LivingEntityUseItemEvent.Start event) {
        if (!(event.getEntity() instanceof Player) || !Hunger.enabled()) return;
        int ticks = QuickFood.tierEatTicks(event.getItem());
        if (ticks > 0) event.setDuration(ticks);
    }
}
