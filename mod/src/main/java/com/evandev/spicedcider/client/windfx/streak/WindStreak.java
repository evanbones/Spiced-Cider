package com.evandev.spicedcider.client.windfx.streak;

import com.evandev.spicedcider.client.windfx.streak.StreakTuning.Fade;
import com.evandev.spicedcider.client.windfx.streak.StreakTuning.Path;

import java.util.Arrays;

public final class WindStreak {
    public enum Gate {
        UNKNOWN, OPEN, BLOCKED
    }

    public StreakShape shape;
    public double x;
    public double y;
    public double z;
    public double prevX;
    public double prevY;
    public double prevZ;
    public double dirX;
    public double dirZ;
    public double strength;
    public double gust;
    public double turbulence;
    public int untilSample;
    public double climb;
    public double veer;
    public int age;
    public int inTicks;
    public int outTicks;
    public boolean fading;
    public boolean active;

    private final Gate[] gates = new Gate[Path.SEGMENTS];
    private long gateTick = Long.MIN_VALUE;
    private long skyTick = Long.MIN_VALUE;
    private boolean skyOpen;

    public void start(StreakShape rolled, double px, double py, double pz, double windX, double windZ,
                      double windStrength, double windTurbulence, int startAge) {
        shape = rolled;
        x = prevX = px;
        y = prevY = py;
        z = prevZ = pz;
        dirX = windX;
        dirZ = windZ;
        strength = windStrength;
        gust = 0.0;
        turbulence = windTurbulence;
        untilSample = Path.RESAMPLE_TICKS;
        climb = 0.0;
        veer = 0.0;
        age = startAge;
        inTicks = 0;
        outTicks = 0;
        fading = false;
        active = true;
        gateTick = Long.MIN_VALUE;
        skyTick = Long.MIN_VALUE;
    }

    public double sideX() {
        return -dirZ;
    }

    public double sideZ() {
        return dirX;
    }

    public int lifetime() {
        return shape.lifetime();
    }

    public void remember() {
        prevX = x;
        prevY = y;
        prevZ = z;
    }

    public void absorb(double sampleStrength, double sampleTurbulence) {
        double k = Path.RESAMPLE_BLEND;
        strength = strength * (1.0 - k) + sampleStrength * k;
        gust = gust * (1.0 - k);
        turbulence = turbulence * (1.0 - k) + sampleTurbulence * k;
        untilSample = Path.RESAMPLE_TICKS;
    }

    public void avoidTerrain(double here, double near, double ahead, double left, double right) {
        double floor = Math.max(Math.max(here, near), ahead) + Path.CLEARANCE;
        double shortfall = floor - y;
        double climbGoal = shortfall > 0.0 ? Math.min(Path.LIFT_GAIN * shortfall, Path.LIFT_MAX) : 0.0;
        double peak = Math.max(Math.max(left, right), ahead);
        double alert = StreakMath.ease((peak + Path.CLEARANCE + Path.SIDE_HEADROOM - y) / Path.SIDE_RAMP);
        double veerGoal = StreakMath.clamp((left - right) * Path.SIDE_GAIN * alert, -Path.SIDE_MAX, Path.SIDE_MAX);
        climb = climb * Path.STEER_KEEP + climbGoal * Path.STEER_BLEND;
        veer = veer * Path.STEER_KEEP + veerGoal * Path.STEER_BLEND;
    }

    public void proposeStep(double[] out) {
        StreakShape.Motion motion = shape.motion();
        double pace = StreakMath.clamp(0.34 + 1.3 * strength + 0.72 * gust, 0.18, 3.1);
        double forward = motion.drift() * pace * Path.STEP_SCALE;
        double jitter = 0.55 + StreakMath.clamp(2.4 * turbulence, 0.0, 1.8);
        double lateral = Path.STEP_SCALE * veer + motion.sway() * jitter * Math.sin(motion.phase() + Path.SWAY_RATE * age);
        out[0] = x + forward * dirX + lateral * sideX();
        out[1] = y + Path.STEP_SCALE * climb;
        out[2] = z + forward * dirZ + lateral * sideZ();
    }

    public void startFading() {
        if (active && !fading) {
            fading = true;
            outTicks = 0;
        }
    }

    public void coast() {
        double momentum = 1.0 - (double) outTicks / Fade.OUT_TICKS;
        double vx = x - prevX;
        double vy = y - prevY;
        double vz = z - prevZ;
        remember();
        x += vx * momentum;
        y += vy * momentum;
        z += vz * momentum;
        if (++outTicks >= Fade.OUT_TICKS) stop();
    }

    public void stop() {
        active = false;
        fading = false;
    }

    public boolean skyCached(long tick) {
        return skyTick == tick;
    }

    public boolean skyOpen() {
        return skyOpen;
    }

    public void cacheSky(long tick, boolean open) {
        skyTick = tick;
        skyOpen = open;
    }

    public Gate gate(long tick, int segment) {
        if (gateTick != tick) {
            gateTick = tick;
            Arrays.fill(gates, Gate.UNKNOWN);
        }
        return gates[segment];
    }

    public void cacheGate(int segment, boolean open) {
        gates[segment] = open ? Gate.OPEN : Gate.BLOCKED;
    }
}
