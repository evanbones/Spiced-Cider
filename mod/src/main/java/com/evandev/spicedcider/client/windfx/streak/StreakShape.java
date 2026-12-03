package com.evandev.spicedcider.client.windfx.streak;

import com.evandev.spicedcider.client.windfx.streak.StreakTuning.Path;
import com.evandev.spicedcider.client.windfx.streak.StreakTuning.Range;

import java.util.Random;

public record StreakShape(Body body, Motion motion, Curl curl, Ripple ripple, Brush brush, int lifetime) {
    public record Body(double length, double arc, double lift) {
    }

    public record Motion(double speed, double drift, double sway, double phase) {
    }

    public record Curl(double amplitude, double frequency, double offset, double sign) {
    }

    public record Ripple(double amplitude, double frequency, double offset, double vertical) {
    }

    public record Brush(double head, double trail, double flicker, double width) {
    }

    private static final double TAU = Math.PI * 2.0;
    private static final Range LENGTH = new Range(6.2, 10.4);
    private static final Range ARC = new Range(-0.34, 0.34);
    private static final Range LIFT = new Range(0.02, 0.12);
    private static final Range SPEED = new Range(0.021, 0.033);
    private static final Range DRIFT = new Range(0.052, 0.098);
    private static final Range SWAY = new Range(0.0012, 0.004);
    private static final Range CURL = new Range(0.018, 0.105);
    private static final Range CURL_FREQUENCY = new Range(0.55, 0.95);
    private static final Range RIPPLE = new Range(0.006, 0.025);
    private static final Range RIPPLE_FREQUENCY = new Range(1.2, 2.25);
    private static final Range RIPPLE_VERTICAL = new Range(0.003, 0.016);
    private static final Range HEAD = new Range(0.1, 0.17);
    private static final Range TRAIL = new Range(0.38, 0.58);
    private static final Range FLICKER = new Range(0.018, 0.052);
    private static final Range WIDTH = new Range(0.58, 0.9);
    private static final Range ANGLE = new Range(0.0, TAU);

    public static StreakShape roll(Random random, double strength, double turbulence) {
        double gust = 0.0;
        double energy = StreakMath.clamp(0.72 * StreakMath.sat(strength / 2.0) + 0.78 * gust, 0.0, 1.35);
        Body body = new Body(
                LENGTH.pick(random) * (0.9 + 0.24 * energy),
                ARC.pick(random) * (1.0 + 0.48 * turbulence),
                LIFT.pick(random) * (1.0 + 0.4 * turbulence));
        Motion motion = new Motion(
                SPEED.pick(random) * (0.82 + 0.42 * energy),
                DRIFT.pick(random) * (0.84 + 0.38 * energy),
                SWAY.pick(random) * coin(random),
                ANGLE.pick(random));
        Curl curl = new Curl(
                CURL.pick(random) * (1.0 + 1.4 * turbulence),
                CURL_FREQUENCY.pick(random),
                ANGLE.pick(random),
                coin(random));
        Ripple ripple = new Ripple(
                RIPPLE.pick(random) * (1.0 + 1.8 * turbulence),
                RIPPLE_FREQUENCY.pick(random),
                ANGLE.pick(random),
                RIPPLE_VERTICAL.pick(random) * (1.0 + turbulence));
        Brush brush = new Brush(
                HEAD.pick(random) * (1.0 + 0.18 * gust),
                TRAIL.pick(random) * (1.0 + 0.16 * energy),
                FLICKER.pick(random),
                WIDTH.pick(random) * (1.0 + 0.12 * gust));
        return new StreakShape(body, motion, curl, ripple, brush, lifetimeOf(brush.trail(), motion.speed()));
    }

    public static int lifetimeOf(double trail, double speed) {
        return Math.max(Path.MIN_LIFETIME, (int) Math.ceil((Path.LIFETIME_TRAVEL + trail) / speed));
    }

    private static double coin(Random random) {
        return random.nextBoolean() ? 1.0 : -1.0;
    }

    public void trace(double baseX, double baseY, double baseZ, double dirX, double dirZ, double turbulence, double time, double[] out) {
        double sideX = -dirZ;
        double sideZ = dirX;
        double drift = motion.phase() + time * (0.12 + 0.08 * turbulence);
        double liveliness = 0.72 + StreakMath.clamp(2.2 * turbulence, 0.0, 1.6);
        for (int k = 0, i = 0; k <= Path.SEGMENTS; k++, i += 3) {
            double t = k / (double) Path.SEGMENTS;
            double arch = Math.sin(Math.PI * t);
            double settle = arch * StreakMath.ease(t / 0.22) * StreakMath.ease((1.0 - t) / 0.28);
            double wiggle = Math.sin(curl.offset() + Math.PI * t * curl.frequency()) * curl.amplitude() * curl.sign()
                    + Math.sin(drift + 1.35 * Math.PI * t) * 0.012
                    + Math.sin(ripple.offset() + Math.PI * t * ripple.frequency()) * ripple.amplitude();
            double lateral = arch * body.arc() + wiggle * settle * liveliness;
            double forward = body.length() * t;
            out[i] = baseX + forward * dirX + lateral * sideX;
            out[i + 1] = baseY + arch * body.lift() + settle * ripple.vertical() * Math.cos(ripple.offset() + 1.7 * Math.PI * t);
            out[i + 2] = baseZ + forward * dirZ + lateral * sideZ;
        }
    }

    public double headAt(int age, double partial) {
        return motion.speed() * (age + partial) - 0.18;
    }

    public double stroke(double t, double time, double head) {
        double ends = StreakMath.ease(t / 0.12) * StreakMath.ease((1.0 - t) / 0.2);
        if (ends <= 0.0) return 0.0;
        double gap = head - t;
        double lead = StreakMath.ease(1.0 - Math.abs(gap) / brush.head());
        double tail = 0.0;
        if (gap >= 0.0 && gap <= brush.trail()) {
            tail = StreakMath.ease(gap / 0.18) * StreakMath.ease((brush.trail() - gap) / brush.trail())
                    * (0.68 + 0.06 * StreakMath.tableSin((float) (Math.PI * t)));
        }
        double shimmer = 1.0 - brush.flicker() + brush.flicker() * StreakMath.tableSin((float) (motion.phase() + 1.8 * time + 3.0 * Math.PI * t));
        double grain = 0.965 + 0.035 * StreakMath.tableSin((float) (ripple.offset() + 2.4 * time + 6.0 * Math.PI * t));
        return ends * shimmer * grain * Math.max(lead, tail);
    }
}
