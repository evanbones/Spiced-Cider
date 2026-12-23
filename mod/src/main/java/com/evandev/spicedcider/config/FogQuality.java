package com.evandev.spicedcider.config;

public enum FogQuality {
    OFF(0, 0.0F),
    LOW(12, 160.0F),
    MEDIUM(20, 224.0F),
    HIGH(32, 320.0F);

    public final int steps;
    public final float distance;

    FogQuality(int steps, float distance) {
        this.steps = steps;
        this.distance = distance;
    }
}
