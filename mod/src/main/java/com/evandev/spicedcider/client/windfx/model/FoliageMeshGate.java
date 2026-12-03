package com.evandev.spicedcider.client.windfx.model;

import com.evandev.spicedcider.client.windfx.interact.FoliageImpulses;
import com.evandev.spicedcider.client.windfx.shader.FoliageShader;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

public final class FoliageMeshGate {
    public static boolean markers() {
        return FoliageShader.markersActive();
    }

    public static boolean impulses() {
        return FoliageImpulses.active();
    }

    @Nullable
    public static float[] impulse(BlockPos pos) {
        FoliageImpulses.Impulse impulse = FoliageImpulses.at(pos);
        return impulse == null ? null : new float[]{impulse.x(), impulse.z()};
    }
}
