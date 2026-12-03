package com.evandev.spicedcider.client.windfx.state;

public final class WindClock {
    private static final float MAX_STEP = 0.25F;
    private static final float MAX_REMAINDER = 0.05F;

    private float time;
    private long lastMs;
    private boolean wasFocused;

    public float tick(boolean hasLevel, boolean paused, boolean focused, long nowMs) {
        if (!hasLevel || paused || !focused || !wasFocused) {
            lastMs = nowMs;
            wasFocused = focused;
            return 0.0F;
        }
        if (lastMs == 0L) {
            lastMs = nowMs;
            return 0.0F;
        }
        float step = Math.max(0.0F, Math.min(MAX_STEP, (nowMs - lastMs) * 0.001F));
        lastMs = nowMs;
        if (step > 0.0F) time += step;
        return step;
    }

    public float read(boolean hasLevel, boolean paused, boolean focused, long nowMs) {
        if (hasLevel && !paused && focused && wasFocused && lastMs != 0L) {
            return time + Math.max(0.0F, Math.min(MAX_REMAINDER, (nowMs - lastMs) * 0.001F));
        }
        return time;
    }

    public float time() {
        return time;
    }

    public void reset() {
        time = 0.0F;
        lastMs = 0L;
    }
}
