package com.evandev.spicedcider.client.windfx.streak;

import com.evandev.spicedcider.client.windfx.streak.StreakTuning.Fade;
import com.evandev.spicedcider.client.windfx.streak.StreakTuning.Pool;
import com.evandev.spicedcider.client.windfx.streak.StreakTuning.Render;

public final class StreakMath {
    public static double sat(double v) {
        return v < 0.0 ? 0.0 : Math.min(v, 1.0);
    }

    public static double ease(double v) {
        double s = sat(v);
        return s * s * (3.0 - 2.0 * s);
    }

    public static double clamp(double v, double min, double max) {
        return v < min ? min : Math.min(v, max);
    }

    public static int roundHalfUp(double v) {
        return (int) Math.floor(v + 0.5);
    }

    public static float tableSin(float v) {
        return (float) Math.sin(((int) (v * 10430.378F) & 65535) * Math.PI * 2.0 / 65536.0);
    }

    public static int targetCount(double strength, double visibility, double density) {
        if (visibility <= 0.0 || strength <= Pool.MIN_WIND) return 0;
        double raw = (Pool.BASE_COUNT + Pool.COUNT_PER_STRENGTH * strength) * Math.min(visibility, Pool.VISIBILITY_CAP) * density;
        return (int) clamp(roundHalfUp(raw), 0, Pool.SLOTS);
    }

    public static double acceptChance(double strength) {
        return strength <= Pool.MIN_WIND ? 0.0 : clamp(Pool.ACCEPT_FLOOR + Pool.ACCEPT_PER_STRENGTH * strength, Pool.ACCEPT_FLOOR, 1.0);
    }

    public static float pixelWidth(double scale, double thickness) {
        double width = Math.max(0.5, thickness * clamp(scale, Render.WIDTH_MIN, Render.WIDTH_MAX));
        return roundHalfUp(width * 4.0) * 0.25F;
    }

    public static double appear(int inTicks, double partial) {
        return ease((inTicks + partial) / Fade.IN_TICKS);
    }

    public static double expire(boolean fading, int age, int lifetime, double partial) {
        return fading ? 1.0 : ease((1.0 - (age + partial) / lifetime) / Fade.END_SPAN);
    }

    public static double vanish(boolean fading, int outTicks, double partial) {
        return fading ? ease(1.0 - (outTicks + partial) / Fade.OUT_TICKS) : 1.0;
    }

    public static double range(double distance) {
        double near = ease((distance - Fade.NEAR_START) / Fade.NEAR_SPAN);
        double far = ease((Fade.FAR_END - distance) / Fade.FAR_SPAN);
        return near * far;
    }

    public static double thinning(double taper) {
        return Render.THIN_FLOOR + (1.0 - Render.THIN_FLOOR) * Math.sqrt(sat(taper));
    }

    public static int alphaByte(double alpha, double taper) {
        return (int) clamp(roundHalfUp(255.0 * alpha * taper), 0, 255);
    }
}
