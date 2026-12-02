package com.evandev.spicedcider.content.effect;

import com.evandev.spicedcider.registry.ModMobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public class AmbientComfort {
    public static final int DURATION = 100;
    private static final int REFRESH_BELOW = 60;

    public static void refresh(LivingEntity entity) {
        MobEffectInstance current = entity.getEffect(ModMobEffects.COMFORT);
        if (current != null && (current.isInfiniteDuration() || current.getDuration() >= REFRESH_BELOW)) return;
        entity.addEffect(new MobEffectInstance(ModMobEffects.COMFORT, DURATION, 0, true, false, true));
    }
}
