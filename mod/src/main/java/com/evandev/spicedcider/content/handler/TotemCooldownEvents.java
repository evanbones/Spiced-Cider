package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingUseTotemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class TotemCooldownEvents {
    private static final String READY_AT = SpicedCider.MOD_ID + ":totem_ready_at";

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onUseTotem(LivingUseTotemEvent event) {
        if (!(event.getEntity() instanceof Player player) || !event.getTotem().is(Items.TOTEM_OF_UNDYING)) return;
        int ticks = SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.totemCooldownSeconds, 0) * 20;
        if (ticks <= 0) return;
        player.getCooldowns().addCooldown(Items.TOTEM_OF_UNDYING, ticks);
        player.getPersistentData().putLong(READY_AT, player.level().getGameTime() + ticks);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        if (!player.getPersistentData().contains(READY_AT)) return;
        long left = player.getPersistentData().getLong(READY_AT) - player.level().getGameTime();
        long limit = SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.totemCooldownSeconds, 0) * 20L;
        if (left > 0 && limit > 0) player.getCooldowns().addCooldown(Items.TOTEM_OF_UNDYING, (int) Math.min(left, limit));
        else player.getPersistentData().remove(READY_AT);
    }
}
