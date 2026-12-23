package com.evandev.spicedcider.util;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

public class HasteWork {
    private static final float SPEED_PER_LEVEL = 0.5F;

    public static float speed(@Nullable Player player) {
        MobEffectInstance haste = player == null ? null : player.getEffect(MobEffects.DIG_SPEED);
        return haste == null ? 1.0F : 1.0F + SPEED_PER_LEVEL * (haste.getAmplifier() + 1);
    }

    public static int scaledTicks(int ticks, @Nullable Player player) {
        return Math.max(1, Math.round(ticks / speed(player)));
    }
}
