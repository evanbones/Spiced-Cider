package com.evandev.spicedcider.client.windfx.model;

import com.evandev.spicedcider.client.windfx.WindFx;
import com.evandev.spicedcider.client.windfx.foliage.FoliageProfile;
import com.evandev.spicedcider.client.windfx.foliage.FoliageProfiles;
import com.evandev.spicedcider.client.windfx.foliage.FoliageShapes;
import com.evandev.spicedcider.client.windfx.foliage.FoliageVertexData;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public record FoliageData(boolean markers, @Nullable FoliageProfile profile, float exposure,
                          @Nullable FoliageShapes.Segment segment, float snowExposure, float snowSway,
                          @Nullable float[] impulse) {
    public static final float NO_SNOW = -1.0F;

    public boolean leafSnow() {
        return snowExposure >= 0.0F;
    }

    @Nullable
    public static FoliageData compute(BlockAndTintGetter level, BlockPos pos, BlockState drawn, BlockState effective) {
        boolean markers = FoliageMeshGate.markers();
        boolean impulses = !markers && FoliageMeshGate.impulses();
        if (!markers && !impulses) return null;
        float snowExposure = NO_SNOW;
        float snowSway = 0.0F;
        if (markers) {
            BlockPos support = FoliageShapes.leafSnowSupport(level, pos, drawn);
            if (support != null) {
                FoliageProfile supportProfile = FoliageProfiles.get(FoliageShapes.effectiveState(level, support));
                if (supportProfile != null) {
                    snowExposure = exposure(level, support);
                    snowSway = supportProfile.swayStrength();
                    if (inWater(level, pos)) snowExposure = 0.0F;
                }
            }
        }
        FoliageProfile profile = FoliageProfiles.get(effective);
        if (profile == null && snowExposure < 0.0F) return null;
        float exposure = 1.0F;
        FoliageShapes.Segment segment = null;
        float[] impulse = null;
        if (profile != null) {
            if (markers) exposure = exposure(level, pos);
            if (profile.plant()) {
                segment = FoliageShapes.segment(level, pos, effective, profile);
                if (impulses && profile.interactive()) impulse = FoliageMeshGate.impulse(pos);
            }
        }
        if (!markers && impulse == null) return null;
        return new FoliageData(markers, profile, exposure, segment, snowExposure, snowSway, impulse);
    }

    public static FoliageData fallback(BlockState drawn) {
        FoliageRenderContext.Entry context = FoliageRenderContext.current();
        if (context != null) {
            FoliageData data = compute(context.level(), context.pos(), drawn, drawn);
            if (data != null) return data;
        }
        return new FoliageData(FoliageMeshGate.markers(), FoliageProfiles.get(drawn), 1.0F, null, NO_SNOW, 0.0F, null);
    }

    private static float exposure(BlockAndTintGetter level, BlockPos pos) {
        if (inWater(level, pos)) return 0.0F;
        return FoliageVertexData.quantizeExposure(WindFx.exposure(level, pos));
    }

    private static boolean inWater(BlockAndTintGetter level, BlockPos pos) {
        return level.getFluidState(pos).is(FluidTags.WATER);
    }
}
