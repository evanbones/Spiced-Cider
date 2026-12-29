package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.util.StormlessSky;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class ThunderstormSleepEvents {

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onSleep(CanPlayerSleepEvent event) {
        Player.BedSleepingProblem problem = event.getProblem();
        if (problem != null && problem != Player.BedSleepingProblem.NOT_SAFE) return;
        if (enabled() && StormlessSky.isStormyDay(event.getLevel())) event.setProblem(Player.BedSleepingProblem.NOT_POSSIBLE_NOW);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onContinueSleeping(CanContinueSleepingEvent event) {
        if (event.getProblem() != null || !(event.getEntity() instanceof Player player)) return;
        if (enabled() && StormlessSky.isStormyDay(player.level())) event.setContinueSleeping(false);
    }

    public static boolean enabled() {
        return SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.noThunderstormSleeping, false);
    }
}
