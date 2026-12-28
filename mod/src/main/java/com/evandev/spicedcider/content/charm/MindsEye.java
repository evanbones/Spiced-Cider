package com.evandev.spicedcider.content.charm;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModItems;
import com.evandev.spicedcider.registry.ModTags;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class MindsEye {
    private static final int HURT_COOLDOWN = 10;
    private static final int LONGEST_INTERVAL = 100;
    private static final Map<LivingEntity, Map<ResourceKey<DamageType>, Hit>> HITS = new WeakHashMap<>();

    private record Hit(long landed, long blockedUntil) {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onIncoming(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide() || !event.getSource().is(ModTags.DamageTypes.CONTINUOUS)) return;
        Map<ResourceKey<DamageType>, Hit> hits = HITS.get(victim);
        ResourceKey<DamageType> type = event.getSource().typeHolder().getKey();
        Hit hit = hits == null ? null : hits.get(type);
        if (hit == null) return;
        long now = victim.level().getGameTime();
        long interval = now - hit.landed;
        if (interval < HURT_COOLDOWN || !Charms.isWearing(victim, ModItems.MINDS_EYE.get())) return;
        if (hit.blockedUntil == 0) {
            if (interval > LONGEST_INTERVAL) return;
            hit = new Hit(hit.landed, hit.landed + interval * 2);
            hits.put(type, hit);
        }
        if (now < hit.blockedUntil) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onDamaged(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide() || !event.getSource().is(ModTags.DamageTypes.CONTINUOUS)) return;
        if (!Charms.isWearing(victim, ModItems.MINDS_EYE.get())) {
            HITS.remove(victim);
            return;
        }
        HITS.computeIfAbsent(victim, entity -> new HashMap<>())
                .put(event.getSource().typeHolder().getKey(), new Hit(victim.level().getGameTime(), 0));
    }
}
