package com.evandev.spicedcider.client.windfx.state;

import net.minecraft.resources.ResourceLocation;

public record WindSampleFx(float strength, float directionX, float directionZ, float turbulence, float exposure,
                           float weatherPower, ResourceLocation profile) {
    public float ambientStrength() {
        return strength;
    }

    public float gustStrength() {
        return 0.0F;
    }

    public float crossX() {
        return -directionZ;
    }

    public float crossZ() {
        return directionX;
    }
}
