package com.evandev.spicedcider.client.windfx.banner;

import net.minecraft.util.Mth;

public final class BannerMath {
    private static final float SAMPLE_INTERVAL = 0.1F;
    private static final float FIRST_STEP = 0.05F;

    public record Tuning(float wind, float gust, float chop, float flutter, float sag) {
    }

    public record View(float billow, float push, float rise, float sway, float gust, float chop) {
    }

    public record Pose(float pitch, float yaw, float roll, float idle, float wind) {
    }

    static float mix(float t, float from, float to) {
        return from + t * (to - from);
    }

    static float clamp(float v, float lo, float hi) {
        return v < lo ? lo : Math.min(v, hi);
    }

    public static float approach(float current, float goal, float rate, float dt) {
        float weight = rate <= 0.0F || dt <= 0.0F ? 0.0F : clamp(1.0F - (float) Math.exp(-rate * dt), 0.0F, 1.0F);
        return mix(weight, current, goal);
    }

    public static float phaseOf(long packedPos, long dimensionSeed) {
        long bits = packedPos ^ dimensionSeed;
        bits ^= bits >>> 33;
        bits *= 0xFF51AFD7ED558CCDL;
        bits ^= bits >>> 33;
        return (bits & 0xFFFF) * 9.58738E-5F;
    }

    static float pressure(boolean wall, float facingWind) {
        return wall ? clamp(0.35F + 0.65F * facingWind, 0.1F, 1.0F) : mix(Math.max(0.0F, facingWind), 0.12F, 1.0F);
    }

    public static final class Goal {
        public float billow;
        public float drift;
        public float push;
        public float gust;
        public float chop;
        public float shelter = 1.0F;
    }

    public static final class Cloth {
        public final float phase;
        public final Goal goal = new Goal();
        public float facing;
        public float lastSeen;
        public float billow;
        public float push;
        public float drift;
        public float gust;
        public float chop;
        public float shelter = 1.0F;
        public float rise;
        public float riseRate;
        public float sway;
        public float swayRate;
        private float wasBillow;
        private float wasPush;
        private float wasGust;
        private float wasChop;
        private float wasRise;
        private float wasSway;
        private float sampledAt = Float.NEGATIVE_INFINITY;
        private float steppedAt;
        private boolean started;

        public Cloth(float phase) {
            this.phase = phase;
        }

        public boolean wantsSample(float clock) {
            return clock - sampledAt >= SAMPLE_INTERVAL;
        }

        public void aim(float clock, boolean wall, float dirX, float dirZ, float ambient, float gustStrength,
                        float turbulence, float exposure, Tuning tuning) {
            sampledAt = clock;
            float radians = facing * Mth.DEG_TO_RAD;
            float sin = Mth.sin(radians);
            float cos = Mth.cos(radians);
            float crossing = dirX * cos - dirZ * sin;
            float facingWind = dirX * sin + dirZ * cos;
            float effective = Math.max(0.0F, ambient * tuning.wind() + gustStrength * tuning.gust());
            float fill = (1.0F - (float) Math.exp(-0.85F * effective)) * pressure(wall, facingWind);
            goal.billow = fill;
            goal.drift = crossing * fill;
            goal.push = facingWind * fill;
            goal.gust = clamp(gustStrength * tuning.gust(), 0.0F, 2.0F);
            goal.chop = clamp(turbulence * tuning.chop(), 0.0F, 2.0F);
            goal.shelter = exposure;
        }

        public float advance(float clock) {
            float dt = started ? clamp(clock - steppedAt, 0.0F, 0.1F) : FIRST_STEP;
            started = true;
            steppedAt = clock;
            wasBillow = billow;
            wasPush = push;
            wasGust = gust;
            wasChop = chop;
            wasRise = rise;
            wasSway = sway;
            return dt;
        }

        public void settle(float dt) {
            billow = approach(billow, goal.billow, goal.billow > billow ? 7.5F : 3.2F, dt);
            drift = approach(drift, goal.drift, 5.0F, dt);
            push = approach(push, goal.push, 5.0F, dt);
            gust = approach(gust, goal.gust, goal.gust > gust ? 9.0F : 3.0F, dt);
            chop = approach(chop, goal.chop, 8.0F, dt);
            shelter = approach(shelter, goal.shelter, 4.0F, dt);

            float riseAim = clamp(goal.billow + 0.045F * goal.gust, 0.0F, 1.1F);
            riseRate += ((riseAim - rise) * 19.0F - riseRate * 6.2F) * dt;
            rise = clamp(rise + riseRate * dt, -0.06F, 1.14F);
            swayRate += ((goal.drift - sway) * 15.0F - swayRate * 6.8F) * dt;
            sway = clamp(sway + swayRate * dt, -1.1F, 1.1F);
        }

        public View view(float partial) {
            return new View(mix(partial, wasBillow, billow), mix(partial, wasPush, push), mix(partial, wasRise, rise),
                    mix(partial, wasSway, sway), mix(partial, wasGust, gust), mix(partial, wasChop, chop));
        }
    }

    public static float idleAngle(int x, int y, int z, float clock) {
        float offset = (7 * x + 9 * y + 13 * z) * Mth.TWO_PI / 100.0F;
        return (-0.0125F + 0.01F * Mth.cos(offset + clock * Mth.TWO_PI / 5.0F)) * Mth.PI;
    }

    private record Limits(float lowest, float highest) {
    }

    private static final Limits STANDING_LIMITS = new Limits(-0.68F, 0.02F);
    private static final Limits WALL_LIMITS = new Limits(-0.58F, 0.02F);
    private static final float[] SIDE_GAIN = {0.035F, -0.016F};
    private static final float[] JITTER_GAIN = {1.0F, -0.45F};
    private static final float[] SIDE_SPAN = {0.045F, 0.022F};
    private static final float[] JITTER_WAVE = {2.1F, 0.83F, 0.004F};

    private static float within(float v, float span) {
        return clamp(v, -span, span);
    }

    private static final float[][] RIPPLES = {
            {1.0F, 1.55F, 0.18F, 0.0F, 0.006F, 0.012F, 0.006F},
            {1.73F, 3.8F, 0.0F, 0.75F, 0.003F, 0.007F, 0.004F}
    };

    private static float ripples(float clock, float phase, float billow, float gust, float chop) {
        float total = 0.0F;
        for (float[] r : RIPPLES) {
            float speed = r[1] + r[2] * gust + r[3] * chop;
            total += Mth.sin(r[0] * phase + clock * speed) * (r[4] + r[5] * billow + r[6] * chop);
        }
        return total;
    }

    public static Pose flag(View view, float clock, float phase, int x, int y, int z, boolean wall, float fade,
                            boolean still, Tuning tuning) {
        float billow = clamp(view.billow(), 0.0F, 1.0F);
        float gust = clamp(view.gust(), 0.0F, 2.0F);
        float chop = clamp(view.chop(), 0.0F, 2.0F);
        float flutter = still ? 0.0F : tuning.flutter();
        Limits limits = wall ? WALL_LIMITS : STANDING_LIMITS;

        float ripples = ripples(clock, phase, billow, gust, chop);
        float liftAmount = clamp(0.55F * view.rise(), 0.0F, 0.64F) / Math.max(0.35F, tuning.sag());
        float facingShare = wall ? 1.0F : clamp(view.push() / Math.max(billow, 0.001F), 0.0F, 1.0F);
        float wind = clamp(ripples * flutter - liftAmount * facingShare, limits.lowest(), limits.highest());

        float jitter = still ? 0.0F : Mth.sin(JITTER_WAVE[0] * clock + JITTER_WAVE[1] * phase) * chop * JITTER_WAVE[2];
        float[] side = new float[2];
        for (int axis = 0; axis < 2; axis++) {
            side[axis] = within(SIDE_GAIN[axis] * view.sway() + JITTER_GAIN[axis] * jitter, SIDE_SPAN[axis]) * fade;
        }

        float idle = idleAngle(x, y, z, clock);
        return new Pose(mix(fade, idle, wind), side[0], side[1], idle, wind);
    }
}
