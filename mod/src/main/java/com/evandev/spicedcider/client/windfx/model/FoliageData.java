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
    private static final int MAX_EMERGE_STEPS = 2;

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
            if (profile.plant()) {
                segment = FoliageShapes.segment(level, pos, effective, profile);
                if (impulses && profile.interactive()) impulse = FoliageMeshGate.impulse(pos);
            }
            if (markers) exposure = exposure(level, emergedPos(level, pos, segment));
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

    private static BlockPos emergedPos(BlockAndTintGetter level, BlockPos pos, @Nullable FoliageShapes.Segment segment) {
        if (segment == null || segment.submerged() || segment.hanging() || !inWater(level, pos)) return pos;
        int above = Math.min(MAX_EMERGE_STEPS, segment.height() - 1 - segment.offset());
        for (int step = 1; step <= above; step++) {
            BlockPos up = pos.above(step);
            if (!inWater(level, up)) return up;
        }
        return pos;
    }

    private static boolean inWater(BlockAndTintGetter level, BlockPos pos) {
        return level.getFluidState(pos).is(FluidTags.WATER);
    }
}
