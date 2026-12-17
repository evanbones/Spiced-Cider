package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class FishingMagnet {
    private static final int MAX_TICKS = 100;
    private static final double MAX_SPEED = 0.9;
    private static final double PULL = 0.3;
    private static final ThreadLocal<Player> FISHER = new ThreadLocal<>();
    private static final Map<ItemEntity, Pull> PULLED = new WeakHashMap<>();

    private static final class Pull {
        final Player player;
        int age;

        Pull(Player player) {
            this.player = player;
        }
    }

    public static void begin(@Nullable Player player) {
        if (player != null && !player.level().isClientSide && SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.magneticFishing, false)) {
            FISHER.set(player);
        }
    }

    public static void end() {
        FISHER.remove();
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        Player player = FISHER.get();
        if (player != null && event.getEntity() instanceof ItemEntity item && !event.getLevel().isClientSide) {
            PULLED.put(item, new Pull(player));
        }
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || PULLED.isEmpty()) return;
        Iterator<Map.Entry<ItemEntity, Pull>> it = PULLED.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<ItemEntity, Pull> entry = it.next();
            ItemEntity item = entry.getKey();
            if (item.level() != level) continue;
            Pull pull = entry.getValue();
            Player player = pull.player;
            if (item.isRemoved() || player.isRemoved() || player.level() != level || ++pull.age > MAX_TICKS) {
                it.remove();
                continue;
            }
            Vec3 delta = player.position().add(0, player.getBbHeight() * 0.5, 0).subtract(item.position());
            double distance = delta.length();
            if (distance < 1.0E-3) continue;
            item.setDeltaMovement(delta.scale(Math.min(MAX_SPEED, distance * PULL) / distance));
            item.hasImpulse = true;
            item.hurtMarked = true;
        }
    }
}
