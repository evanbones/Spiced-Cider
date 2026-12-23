package com.evandev.spicedcider.compat.polytone;

import com.evandev.spicedcider.mixin.polytone.ColoredLightsManagerAccessor;
import com.evandev.spicedcider.mixin.polytone.PolyShaderPointLightsAccessor;
import net.mehvahdjukaar.polytone.Polytone;
import net.minecraft.world.phys.Vec3;

public final class FogPointLights {

    public static int pack(Vec3 camera, float[] positions, float[] colors, int max, float range) {
        if (!(((ColoredLightsManagerAccessor) Polytone.COLORED_LIGHTS).spicedcider$getPointLightStorage() instanceof PolyShaderPointLightsAccessor lights)) return 0;
        lights.spicedcider$repackIfStale(camera);
        float[] sourcePositions = lights.spicedcider$getPositions();
        float[] sourceColors = lights.spicedcider$getColors();
        int total = lights.spicedcider$getCount();
        float[] distances = new float[max];
        int count = 0;
        for (int i = 0; i < total; i++) {
            int from = i * 4;
            float level = sourcePositions[from + 3];
            float brightness = Math.max(sourceColors[from], Math.max(sourceColors[from + 1], sourceColors[from + 2]));
            if (level < 1.0F || brightness <= 0.0F) continue;
            float x = sourcePositions[from];
            float y = sourcePositions[from + 1];
            float z = sourcePositions[from + 2];
            float distance = x * x + y * y + z * z;
            if (distance > range * range || count == max && distance >= distances[max - 1]) continue;
            int slot = count < max ? count++ : max - 1;
            while (slot > 0 && distances[slot - 1] > distance) {
                distances[slot] = distances[slot - 1];
                System.arraycopy(positions, (slot - 1) * 4, positions, slot * 4, 4);
                System.arraycopy(colors, (slot - 1) * 4, colors, slot * 4, 4);
                slot--;
            }
            distances[slot] = distance;
            System.arraycopy(sourcePositions, from, positions, slot * 4, 4);
            System.arraycopy(sourceColors, from, colors, slot * 4, 4);
        }
        return count;
    }
}
