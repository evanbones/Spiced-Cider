package com.evandev.spicedcider.util;

import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public class StormlessSky {
    private static final int NIGHT_DARKEN = 4;

    public static int darken(Level level) {
        double rain = 1.0 - level.getRainLevel(1.0F) * 5.0 / 16.0;
        double sun = 0.5 + 2.0 * Mth.clamp(Mth.cos(level.getTimeOfDay(1.0F) * (float) (Math.PI * 2)), -0.25, 0.25);
        return (int) ((1.0 - sun * rain) * 11.0);
    }

    public static boolean isStormyDay(Level level) {
        return level.getThunderLevel(1.0F) > 0.0F && !level.dimensionType().hasFixedTime() && darken(level) < NIGHT_DARKEN;
    }
}
