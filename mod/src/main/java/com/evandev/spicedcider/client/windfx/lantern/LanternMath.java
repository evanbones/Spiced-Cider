package com.evandev.spicedcider.client.windfx.lantern;

import net.minecraft.util.Mth;

public final class LanternMath {
    public static final float TILT_LIMIT = 40.0F;
    private static final float MAX_LEAN = 32.0F;
    private static final float LEAN_GAIN = 4.0F;

    public record Rig(int links, float drive, float pace, float tiltSpring, float twistSpring, float tiltDamping) {
        public static Rig of(int links) {
            int shortRun = Math.min(links, 8);
            int longRun = Math.min(links, 12);
            float stretch = (float) Math.sqrt(1.0F + longRun * 0.18F);
            return new Rig(links,
                    clamp(0.9F + shortRun * 0.045F, 0.9F, 1.25F),
                    clamp(1.0F / stretch, 0.45F, 0.92F),
                    0.02F / stretch,
                    0.012F / stretch,
                    mix(longRun / 12.0F, 0.968F, 0.978F));
        }
    }

    public record Breeze(float strength, float turbulence, float exposure, float dirX, float dirZ) {
    }

    public record Aim(float tiltX, float tiltZ, float twist, float lean) {
        public static final Aim REST = new Aim(0.0F, 0.0F, 0.0F, 0.0F);

        Aim scaled(float factor) {
            return new Aim(tiltX * factor, tiltZ * factor, twist * factor, lean);
        }
    }

    static float mix(float t, float from, float to) {
        return from + t * (to - from);
    }

    static float clamp(float v, float lo, float hi) {
        return v < lo ? lo : Math.min(v, hi);
    }

    private static float length(float x, float z) {
        return (float) Math.sqrt(x * x + z * z);
    }

    private static float ease(float x) {
        float c = clamp(x, 0.0F, 1.0F);
        return c * c * (3.0F - 2.0F * c);
    }

    public static float phase(int x, int y, int z) {
        int hashed = Mth.murmurHash3Mixer(x * 73428767 ^ y * 9122719 ^ z * 42317861);
        return (hashed & 0xFFFF) / 65535.0F * Mth.TWO_PI;
    }

    public static float curve(float along, int links) {
        float sharpness = mix(clamp((links - 3) / 8.0F, 0.0F, 1.0F), 1.45F, 1.05F);
        return (float) Math.pow(ease(along), sharpness);
    }

    private static final float[][] WAVES = {
            {1.17F, 0.11F, 1.71F},
            {0.31F, 0.12F, 1.0F},
            {0.73F, 0.09F, 1.37F},
            {0.49F, 0.05F, 2.3F}
    };
    private static final int PUSH = 0;
    private static final int DRIFT = 1;
    private static final int WOBBLE = 2;
    private static final int TWIST = 3;
    private static final float[][] REACH = {
            {0.18F, 0.42F},
            {0.07F, 0.12F},
            {0.05F, 0.11F},
            {0.1F, 0.45F}
    };

    private static float wave(int row, float t, float lateral, float phase) {
        float[] k = WAVES[row];
        return Mth.sin(k[0] * t + k[1] * lateral + k[2] * phase);
    }

    private static float span(int row, float chop) {
        return REACH[row][0] + REACH[row][1] * chop;
    }

    public static Aim aim(int x, int z, Rig rig, float clock, Breeze air, float sway, float phase) {
        float reach = sway * mix(air.exposure(), 0.12F, 1.0F);
        float lateral = x * -air.dirZ() + z * air.dirX();
        float t = clock * rig.pace();
        float chop = air.turbulence();
        float[] swing = new float[WAVES.length];
        for (int row = 0; row < WAVES.length; row++) swing[row] = wave(row, t, lateral, phase);

        float push = 0.82F + swing[PUSH] * span(PUSH, clamp(chop, 0.0F, 1.0F));
        float drift = swing[DRIFT] * span(DRIFT, chop);
        float wobble = swing[WOBBLE] * span(WOBBLE, chop);

        float headingX = air.dirX() - air.dirZ() * drift;
        float headingZ = air.dirZ() + air.dirX() * drift;
        float headingLength = length(headingX, headingZ);
        if (headingLength > 0.001F) {
            headingX /= headingLength;
            headingZ /= headingLength;
        }
        headingX -= air.dirZ() * wobble;
        headingZ += air.dirX() * wobble;

        float lean = clamp(LEAN_GAIN * (0.22F + 2.55F * air.strength()) * reach * rig.drive() * push, 0.0F, MAX_LEAN);
        float twist = swing[TWIST] * (span(TWIST, chop) + 0.32F * air.strength()) * reach;
        float heading = length(headingX, headingZ);
        if (heading <= 0.001F) return new Aim(0.0F, 0.0F, twist, lean);
        return new Aim(headingX / heading * lean, headingZ / heading * lean, twist, lean);
    }

    public static final class Pendulum {
        public float tiltX;
        public float tiltZ;
        public float twist;
        public float spinX;
        public float spinZ;
        public float twistRate;
        public float hush;
        public long probedAt;
        public boolean probed;
        private double clock;

        public Pendulum(double tick) {
            clock = tick;
        }

        public float elapse(double tick) {
            float passed = (float) (tick - clock);
            clock = tick;
            return passed < 0.0F ? 0.0F : Math.min(passed, 2.0F);
        }

        public float lean() {
            return length(tiltX, tiltZ);
        }

        public void step(Aim aim, Rig rig, float dt) {
            Aim goal = aim.scaled(mix(clamp(hush, 0.0F, 1.0F), 1.0F, 0.18F));
            spinX += (goal.tiltX() - tiltX) * rig.tiltSpring() * dt;
            spinZ += (goal.tiltZ() - tiltZ) * rig.tiltSpring() * dt;
            twistRate += (goal.twist() - twist) * rig.twistSpring() * dt;

            float tiltDrag = (float) Math.pow(rig.tiltDamping(), dt);
            spinX *= tiltDrag;
            spinZ *= tiltDrag;
            twistRate *= (float) Math.pow(0.93, dt);

            tiltX += spinX * dt;
            tiltZ += spinZ * dt;
            twist += twistRate * dt;
            hush *= (float) Math.pow(0.9, dt);
            limit();
        }

        private void limit() {
            float lean = lean();
            if (lean <= TILT_LIMIT) return;
            float outX = tiltX / lean;
            float outZ = tiltZ / lean;
            tiltX = outX * TILT_LIMIT;
            tiltZ = outZ * TILT_LIMIT;
            float outward = spinX * outX + spinZ * outZ;
            if (outward > 0.0F) {
                spinX -= outX * outward;
                spinZ -= outZ * outward;
            }
        }

        public void brace(float clearFraction) {
            float keep = clearFraction * 0.995F;
            tiltX *= keep;
            tiltZ *= keep;
            twist *= keep;
            float lean = lean();
            if (lean > 0.001F) {
                float outX = tiltX / lean;
                float outZ = tiltZ / lean;
                float outward = spinX * outX + spinZ * outZ;
                if (outward > 0.0F) {
                    spinX -= 1.05F * outward * outX;
                    spinZ -= 1.05F * outward * outZ;
                }
                float recoil = clamp((1.0F - keep) * 0.025F, 0.0F, 0.01F);
                spinX -= outX * recoil;
                spinZ -= outZ * recoil;
            }
            twistRate *= 0.35F;
            hush = Math.max(hush, 0.55F);
        }
    }
}
