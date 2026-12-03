package com.evandev.spicedcider.client.windfx.state;

import net.minecraft.resources.ResourceLocation;

public record WindState(boolean coremodWind, float directionX, float directionZ, float rawStrength,
                        float strengthMultiplier, float turbulenceMultiplier, float turbulenceBase,
                        float rain, float thunder, float weatherPower, ResourceLocation profile) {
    public static final WindState CALM = new WindState(false, WindFxMath.FALLBACK_DIRECTION_X, WindFxMath.FALLBACK_DIRECTION_Z,
            0.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, WindProfile.NEUTRAL.id());

    public float crossX() {
        return -directionZ;
    }

    public float crossZ() {
        return directionX;
    }

    public float ambientStrengthRaw() {
        return rawStrength * strengthMultiplier;
    }

    public float ambientStrength() {
        return WindFxMath.softCap(ambientStrengthRaw());
    }

    public float ambientTurbulence() {
        return turbulenceBase * turbulenceMultiplier;
    }

    public float lull() {
        return 0.0F;
    }

    public int gustCount() {
        return 0;
    }
}
