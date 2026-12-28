package com.evandev.spicedcider.config;

public enum FogQuality {
    OFF(0, 0, 0.0F, 0),
    SIMPLE(0, 0, 0.0F, 0),
    LOW(12, 8, 160.0F, 360),
    MEDIUM(20, 14, 224.0F, 540),
    HIGH(32, 24, 320.0F, 720);

    public final int steps;
    public final int farSteps;
    public final float distance;
    public final int maxLines;

    FogQuality(int steps, int farSteps, float distance, int maxLines) {
        this.steps = steps;
        this.farSteps = farSteps;
        this.distance = distance;
        this.maxLines = maxLines;
    }

    public boolean volumetric() {
        return steps > 0;
    }
}
