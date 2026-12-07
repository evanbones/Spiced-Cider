package com.evandev.spicedcider.compat.polytone;

import com.evandev.spicedcider.mixin.polytone.ColoredLightsManagerAccessor;
import net.mehvahdjukaar.polytone.Polytone;
import net.mehvahdjukaar.polytone.api.ResolvedPointLight;
import net.mehvahdjukaar.polytone.content.shaders.light.PointLightStorage;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public final class HandLanternTint {

    public static void set(Object key, Vec3 pos, float radius) {
        PointLightStorage storage = storage();
        if (storage == null) return;
        int color = PolytoneLodLight.lightColor(Blocks.LANTERN.defaultBlockState());
        if (color == -1) {
            storage.remove(key);
            return;
        }
        storage.set(key, pos.x, pos.y, pos.z, new ResolvedPointLight(color, radius, 1.0F));
    }

    public static void remove(Object key) {
        PointLightStorage storage = storage();
        if (storage != null) storage.remove(key);
    }

    private static PointLightStorage storage() {
        return ((ColoredLightsManagerAccessor) (Object) Polytone.COLORED_LIGHTS).spicedcider$getPointLightStorage();
    }
}
