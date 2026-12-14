package com.evandev.spicedcider.compat.moonlight.client;

import com.evandev.spicedcider.wind.client.ClientWind;
import net.mehvahdjukaar.moonlight.api.util.WindHelper;
import net.minecraft.world.phys.Vec3;

public final class MoonlightWind {
    private static final double SCALE = 0.3;

    public static void register() {
        WindHelper.modifyProvider(previous -> (level, pos) -> {
            if (!level.isClientSide()) return previous.getWind(level, pos);
            if (!ClientWind.active()) return Vec3.ZERO;
            double strength = ClientWind.exposedStrength(pos.x, pos.y, pos.z) * SCALE;
            return new Vec3(ClientWind.directionX() * strength, 0.0, ClientWind.directionZ() * strength);
        });
    }
}
