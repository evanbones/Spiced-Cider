package com.evandev.spicedcider.client.windfx.interact;

public final class InteractMath {
    public static final int X = 0;
    public static final int MIN_Y = 1;
    public static final int MAX_Y = 2;
    public static final int Z = 3;
    public static final int RADIUS = 4;
    public static final int TRAIL_X = 5;
    public static final int TRAIL_Z = 6;
    public static final int STRENGTH = 7;
    public static final int FIELDS = 8;

    public static final long CONTACT_LIFE_MS = 1050L;
    public static final double MIN_UPLOAD_STRENGTH = 0.035;
    public static final double PUSH_SCALE = 0.34;

    private static final double CONTACT_GLIDE_PER_MS = 0.0095;
    private static final double WAKE_GAIN = 5.5;
    private static final double WAKE_LENGTH = 1.55;
    private static final double STILL_PUSH = 0.34;
    private static final double MOVING_PUSH = 1.06;
    private static final double NUDGE_CAP = 0.62;
    private static final double NUDGE_CAP_SQ = NUDGE_CAP * NUDGE_CAP;
    private static final double NUDGE_FOLLOW = 0.68;
    private static final double NUDGE_SETTLE_RATE = 4.8;
    private static final double NUDGE_SETTLE_MAX_S = 0.25;
    private static final double NUDGE_VISIBLE_SQ = 1.44e-4;
    private static final double NUDGE_MIN = 0.012;

    public enum Body {
        PLAIN, PROJECTILE, MINECART, HORSE, GLIDER
    }

    public static double ease(double x) {
        double k = x <= 0.0 ? 0.0 : (x >= 1.0 ? 1.0 : x);
        return k * k * (3.0 - 2.0 * k);
    }

    public static double limit(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    public static double wakeOf(double speed) {
        return limit(WAKE_GAIN * speed, 0.0, 1.0);
    }

    public static double reachOf(Body body, double width, double height) {
        double base = limit(0.9 + 0.45 * Math.max(0.0, width - 0.6) + 0.08 * Math.max(0.0, height - 1.8), 0.9, 2.6);
        return switch (body) {
            case PROJECTILE -> Math.min(base, 0.55);
            case MINECART -> Math.max(base, 1.45);
            case GLIDER -> Math.max(base, 1.8);
            default -> base;
        };
    }

    public static double weightOf(Body body, double width, double height) {
        double base = limit(1.0 + 0.28 * Math.max(0.0, width - 0.6) + 0.08 * Math.max(0.0, height - 1.8), 1.0, 1.8);
        return switch (body) {
            case PROJECTILE -> 0.22;
            case HORSE -> Math.max(base, 1.65);
            case MINECART -> Math.max(base, 1.4);
            case GLIDER -> Math.max(base, 1.55);
            default -> base;
        };
    }

    public static double[] footprint(double x, double minY, double maxY, double z, double width, double height,
                                     double velX, double velZ, Body body, double userStrength) {
        double speed = Math.hypot(velX, velZ);
        double wake = wakeOf(speed);
        double[] out = new double[FIELDS];
        out[X] = x;
        out[MIN_Y] = minY;
        out[MAX_Y] = maxY;
        out[Z] = z;
        if (speed > 0.001) {
            double tail = -WAKE_LENGTH * wake / speed;
            out[TRAIL_X] = velX * tail;
            out[TRAIL_Z] = velZ * tail;
        }
        out[RADIUS] = limit((reachOf(body, width, height) + 0.5 * width) * (1.0 + 0.16 * wake), 0.9, 2.6);
        out[STRENGTH] = weightOf(body, width, height) * userStrength * (STILL_PUSH + (MOVING_PUSH - STILL_PUSH) * wake);
        return out;
    }

    public static double contactBlend(long sinceRefreshMs) {
        return ease(sinceRefreshMs * CONTACT_GLIDE_PER_MS);
    }

    public static double contactFade(long sinceTouchedMs) {
        return ease(1.0 - sinceTouchedMs / (double) CONTACT_LIFE_MS);
    }

    public static double[] blend(double[] from, double[] to, double t, double[] out) {
        for (int i = 0; i < FIELDS; i++) out[i] = from[i] + (to[i] - from[i]) * t;
        return out;
    }

    public static double forceAge(long sinceCreatedMs, long lifetimeMs) {
        return limit(sinceCreatedMs / (double) Math.max(lifetimeMs, 1L), 0.0, 1.0);
    }

    public static double forceLevel(double strength, double age) {
        return strength * ease(1.0 - age);
    }

    public static float blastRadius(float power) {
        return (float) limit(2.15 * power, 2.5, 9.0);
    }

    public static float blastStrength(float power) {
        return (float) limit(0.75 + 0.28 * power, 0.9, 2.2);
    }

    public static double[] addForce(double fx, double fy, double fz, double radius, double level,
                                    double x, double y, double z, double[] sum) {
        double ox = x - fx;
        double oz = z - fz;
        double flat = Math.hypot(ox, oz);
        if (flat < 0.001) return sum;
        double distance = Math.hypot(flat, 0.35 * Math.abs(y - fy));
        if (distance >= radius) return sum;
        double scale = ease(1.0 - distance / radius) * level / flat;
        sum[0] += ox * scale;
        sum[1] += oz * scale;
        return sum;
    }

    public static double[] nudge(double cx, double cz, double[] print, double[] out) {
        double tx = print[TRAIL_X];
        double tz = print[TRAIL_Z];
        double trailSq = tx * tx + tz * tz;
        double along = trailSq > 1.0e-6 ? limit(((cx - print[X]) * tx + (cz - print[Z]) * tz) / trailSq, 0.0, 1.0) : 0.0;
        double ox = cx - print[X] - tx * along;
        double oz = cz - print[Z] - tz * along;
        double gap = Math.hypot(ox, oz);
        double reach = Math.max(print[RADIUS], 0.001);
        out[0] = 0.0;
        out[1] = 0.0;
        if (gap >= reach) return out;
        double size = ease(1.0 - gap / reach) * print[STRENGTH] * PUSH_SCALE;
        if (size <= NUDGE_MIN) return out;
        if (gap > 0.001) {
            out[0] = ox / gap * size;
            out[1] = oz / gap * size;
        } else if (trailSq > 1.0e-6) {
            double trail = Math.sqrt(trailSq);
            out[0] = -tx / trail * size;
            out[1] = -tz / trail * size;
        } else {
            out[0] = size;
        }
        return capNudge(out);
    }

    public static double[] capNudge(double[] v) {
        double sq = v[0] * v[0] + v[1] * v[1];
        if (sq > NUDGE_CAP_SQ) {
            double k = NUDGE_CAP / Math.sqrt(sq);
            v[0] *= k;
            v[1] *= k;
        }
        return v;
    }

    public static double[] follow(double[] current, double[] target) {
        for (int i = 0; i < 2; i++) current[i] = current[i] * (1.0 - NUDGE_FOLLOW) + target[i] * NUDGE_FOLLOW;
        return capNudge(current);
    }

    public static double[] settle(double[] current, long elapsedMs) {
        double k = Math.exp(-NUDGE_SETTLE_RATE * limit(elapsedMs / 1000.0, 0.0, NUDGE_SETTLE_MAX_S));
        current[0] *= k;
        current[1] *= k;
        return current;
    }

    public static boolean visible(double x, double z) {
        return x * x + z * z > NUDGE_VISIBLE_SQ;
    }
}
