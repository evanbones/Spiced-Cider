package com.evandev.spicedcider.client.windfx.state;

public final class WindFxMath {
    public static final float TWO_PI = (float) (Math.PI * 2.0);
    public static final float FALLBACK_DIRECTION_X = (float) Math.sin(Math.toRadians(125.0));
    public static final float FALLBACK_DIRECTION_Z = (float) -Math.cos(Math.toRadians(125.0));

    private static final float HEIGHT_FLOOR = 0.3F;
    private static final float HEIGHT_SPAN = 0.7F;
    private static final float HEIGHT_GAIN = 0.25F;
    private static final float CALM_CHURN = 0.035F;
    private static final float RAIN_CHURN = 0.075F;
    private static final float STORM_CHURN = 0.24F;
    private static final float[][] DRIFT = {{0.12F, 0.014F, 1.0F, 0.0F}, {0.08F, 0.0063F, 1.73F, 0.0F}};
    private static final float PHASE_PER_UNIT = 9.5875264e-5F;

    public static float unit(float v) {
        return v < 0.0F ? 0.0F : Math.min(v, 1.0F);
    }

    public static float ease(float v) {
        float t = unit(v);
        return t * t * (3.0F - 2.0F * t);
    }

    public static float mix(float a, float b, float t) {
        return a + (b - a) * t;
    }

    public static float approach(float current, float target, float rate, float dt) {
        float share = rate <= 0.0F || dt <= 0.0F ? 0.0F : unit(1.0F - (float) Math.exp(-rate * dt));
        return current + (target - current) * share;
    }

    public static float softCap(float raw) {
        float r = Math.max(raw, 0.0F);
        float over = Math.max(r - 1.0F, 0.0F);
        return Math.min(r, 1.0F) + over / (1.0F + 2.0F * over);
    }

    public static float weatherPowerTarget(float rain, float thunder, float clear, float rainPower, float thunderPower) {
        return mix(mix(clear, rainPower, rain), thunderPower, thunder);
    }

    public static float turbulenceBase(float rain, float thunder, float scale, boolean weatherDriven) {
        if (!weatherDriven) return 0.0F;
        return (CALM_CHURN + RAIN_CHURN * rain + STORM_CHURN * thunder) * scale;
    }

    public static float fallbackAmbientTarget(float weatherPower, float time, float phase, float overall) {
        float wobble = 1.0F;
        for (float[] wave : DRIFT) wobble += wave[0] * (float) Math.sin(wave[1] * time + wave[2] * phase);
        return weatherPower * wobble * overall;
    }

    public static float altitude(double y, int minY, int height, float influence, float profileInfluence) {
        float boost = 0.0F;
        if (influence > 0.0F) {
            float n = unit((float) ((y - minY) / Math.max(1, height)));
            boost = 1.0F + ease((n - HEIGHT_FLOOR) / HEIGHT_SPAN) * influence * HEIGHT_GAIN - 1.0F;
        }
        return 1.0F + boost * profileInfluence;
    }

    public static long dimensionSeed(String namespace, String path) {
        long h = 31 * namespace.hashCode() + path.hashCode();
        for (long k : new long[]{0xff51afd7ed558ccdL, 0xc4ceb9fe1a85ec53L}) {
            h ^= h >>> 33;
            h *= k;
        }
        return h ^ (h >>> 33);
    }

    public static float seedPhase(long seed) {
        return (seed & 0xFFFFL) * PHASE_PER_UNIT;
    }
}
