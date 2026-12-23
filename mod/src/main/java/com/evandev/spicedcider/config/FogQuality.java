package com.evandev.spicedcider.config;

public enum FogQuality {
    OFF(0, 0, 0.0F),
    LOW(12, 8, 160.0F),
    MEDIUM(20, 14, 224.0F),
    HIGH(32, 24, 320.0F);

    public final int steps;
    public final int farSteps;
    public final float distance;

    FogQuality(int steps, int farSteps, float distance) {
        this.steps = steps;
        this.farSteps = farSteps;
        this.distance = distance;
    }
}
