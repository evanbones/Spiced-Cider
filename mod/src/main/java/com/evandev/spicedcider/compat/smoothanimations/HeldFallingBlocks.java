package com.evandev.spicedcider.compat.smoothanimations;

import com.evandev.spicedcider.SpicedCider;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public final class HeldFallingBlocks {
    private static final int GRACE_TICKS = 60;
    private static final int SWEEP_INTERVAL = 20;
    private static final Reference2IntOpenHashMap<Entity> HELD = new Reference2IntOpenHashMap<>();

    private static ClientLevel trackedLevel;
    private static int ticks;

    public static void held(ClientLevel level, Entity entity) {
        if (level != trackedLevel) {
            HELD.clear();
            trackedLevel = level;
        }
        HELD.putIfAbsent(entity, ticks);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (HELD.isEmpty()) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != trackedLevel) {
            HELD.clear();
            trackedLevel = minecraft.level;
            return;
        }
        if (minecraft.isPaused() || ++ticks % SWEEP_INTERVAL != 0) return;
        ObjectIterator<Reference2IntMap.Entry<Entity>> iterator = HELD.reference2IntEntrySet().fastIterator();
        while (iterator.hasNext()) {
            Reference2IntMap.Entry<Entity> entry = iterator.next();
            Entity entity = entry.getKey();
            if (entity.isRemoved()) {
                iterator.remove();
            } else if (ticks - entry.getIntValue() >= GRACE_TICKS) {
                iterator.remove();
                entity.setRemoved(Entity.RemovalReason.DISCARDED);
                entity.onClientRemoval();
            }
        }
    }
}
