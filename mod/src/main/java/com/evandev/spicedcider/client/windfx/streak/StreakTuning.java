package com.evandev.spicedcider.client.windfx.streak;

import java.util.Random;

public final class StreakTuning {
    public record Range(double min, double max) {
        public double pick(Random random) {
            return min + random.nextDouble() * (max - min);
        }
    }

    public static final class Pool {
        public static final int SLOTS = 20;
        public static final double MIN_WIND = 0.015;
        public static final double BASE_COUNT = 2.0;
        public static final double COUNT_PER_STRENGTH = 8.0;
        public static final double VISIBILITY_CAP = 1.6;
        public static final double ACCEPT_FLOOR = 0.12;
        public static final double ACCEPT_PER_STRENGTH = 1.4;
    }

    public static final class Spawn {
        public static final int ATTEMPTS = 12;
        public static final int POSITION_TRIES = 12;
        public static final double UPWIND_CHANCE = 0.72;
        public static final Range UPWIND = new Range(-30.0, -6.0);
        public static final Range NEARBY = new Range(-8.0, 18.0);
        public static final Range SPREAD = new Range(12.0, 34.0);
        public static final double GROUND_OFFSET = 0.28;
        public static final double GROUND_SPAN = 3.4;
        public static final double GROUND_CURVE = 1.7;
        public static final double RAISED_CHANCE = 0.08;
        public static final Range RAISED = new Range(1.6, 3.8);
        public static final Range EYE = new Range(-0.9, 4.8);
        public static final double LAYER_CURVE = 1.65;
        public static final double SPACING = 7.5;
        public static final double SPACING_HEIGHT = 2.8;
    }

    public static final class Path {
        public static final int SEGMENTS = 24;
        public static final double CLEARANCE = 1.45;
        public static final double LIFT_GAIN = 0.18;
        public static final double LIFT_MAX = 0.58;
        public static final double NEAR_PROBE = 2.925;
        public static final double FAR_PROBE = 6.5;
        public static final double SIDE_PROBE = 3.6;
        public static final double SIDE_HEADROOM = 3.0;
        public static final double SIDE_RAMP = 5.5;
        public static final double SIDE_GAIN = 0.026;
        public static final double SIDE_MAX = 0.18;
        public static final double STEER_KEEP = 0.56;
        public static final double STEER_BLEND = 0.44;
        public static final double STEP_SCALE = 0.34;
        public static final double SWAY_RATE = 0.045;
        public static final int RESAMPLE_TICKS = 2;
        public static final double RESAMPLE_BLEND = 0.42;
        public static final double ALIGNMENT = 0.92;
        public static final double DESPAWN_DISTANCE_SQR = 56.0 * 56.0;
        public static final int MIN_LIFETIME = 56;
        public static final double LIFETIME_TRAVEL = 1.18;
    }

    public static final class Fade {
        public static final int IN_TICKS = 26;
        public static final int OUT_TICKS = 18;
        public static final double END_SPAN = 0.34;
        public static final double SKIP = 0.01;
        public static final double NEAR_START = 1.75;
        public static final double NEAR_SPAN = 3.25;
        public static final double FAR_END = 56.0;
        public static final double FAR_SPAN = 18.0;
    }

    public static final class Render {
        public static final double ALPHA_SCALE = 0.88;
        public static final double ALPHA_SKIP = 0.006;
        public static final double TAPER_SKIP = 0.002;
        public static final float HALO_WIDTH = 1.35F;
        public static final float CORE_WIDTH = 0.56F;
        public static final float HALO_OPACITY = 0.2F;
        public static final double WIDTH_MIN = 0.32;
        public static final double WIDTH_MAX = 1.35;
        public static final double THIN_FLOOR = 0.42;
        public static final int RED = 232;
        public static final int GREEN = 246;
        public static final int BLUE = 255;
    }
}
