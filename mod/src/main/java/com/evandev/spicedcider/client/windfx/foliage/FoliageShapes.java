package com.evandev.spicedcider.client.windfx.foliage;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.PinkPetalsBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.jetbrains.annotations.Nullable;

public final class FoliageShapes {
    public static final int MAX_ROOT_STEPS = 31;
    public static final int MAX_COLUMN = 32;

    public interface EffectiveState {
        BlockState get(BlockGetter level, BlockPos pos, BlockState state);
    }

    private static volatile EffectiveState effectiveState = (level, pos, state) -> state;

    public static final int SLICE_MARGIN = 1;

    public record Segment(int offset, int height, boolean hanging, float localScale, boolean submerged) {
        public static final Segment SINGLE = new Segment(0, 1, false, 1.0F, false);

        public Segment(int offset, int height, boolean hanging, float localScale) {
            this(offset, height, hanging, localScale, false);
        }
    }

    private static final class Cut extends RuntimeException {
        static final Cut INSTANCE = new Cut();

        private Cut() {
            super(null, null, false, false);
        }
    }

    public static void setEffectiveState(EffectiveState resolver) {
        effectiveState = resolver;
    }

    public static BlockState effectiveState(BlockGetter level, BlockPos pos) {
        return effectiveState.get(level, pos, level.getBlockState(pos));
    }

    public static BlockState effectiveState(BlockGetter level, BlockPos pos, BlockState state) {
        return effectiveState.get(level, pos, state);
    }

    public static Segment segment(BlockGetter level, BlockPos pos, BlockState state, FoliageProfile profile) {
        if (level instanceof Level || !profile.column() || state.getBlock() instanceof DoublePlantBlock) {
            return segment(level, pos, state, profile, Integer.MIN_VALUE, Integer.MAX_VALUE);
        }
        int base = SectionPos.blockToSectionCoord(pos.getY()) << 4;
        try {
            return segment(level, pos, state, profile, base - SLICE_MARGIN, base + 15 + SLICE_MARGIN);
        } catch (Cut cut) {
            Segment cached = FoliageColumns.cached(pos);
            if (cached != null) return cached;
            return FoliageColumns.resolve(pos.immutable(), segmentClamped(level, pos, state, profile, base - SLICE_MARGIN, base + 15 + SLICE_MARGIN));
        }
    }

    static Segment segment(BlockGetter level, BlockPos pos, BlockState state, FoliageProfile profile, int minY, int maxY) {
        if (state.getBlock() instanceof DoublePlantBlock) {
            boolean upper = state.getOptionalValue(DoublePlantBlock.HALF).orElse(DoubleBlockHalf.LOWER) == DoubleBlockHalf.UPPER;
            if (submerged(level, upper ? pos : pos.above())) return sunk(profile);
            return sanitize(upper ? 1 : 0, 2, false, profile.heightScale());
        }
        if (state.getBlock() instanceof PinkPetalsBlock) {
            return sanitize(0, 1, false, profile.heightScale() * 16.0F / 3.0F);
        }
        if (profile.column()) return column(level, pos, profile, minY, maxY, true);
        return sanitize(0, 1, false, profile.heightScale());
    }

    private static Segment segmentClamped(BlockGetter level, BlockPos pos, BlockState state, FoliageProfile profile, int minY, int maxY) {
        return column(level, pos, profile, minY, maxY, false);
    }

    private static Segment column(BlockGetter level, BlockPos pos, FoliageProfile profile, int minY, int maxY, boolean strict) {
        boolean hanging = profile.hanging();
        int toAnchor = hanging ? 1 : -1;
        BlockPos.MutableBlockPos cursor = pos.mutable();
        int offset = 0;
        while (offset < MAX_ROOT_STEPS) {
            int y = pos.getY() + toAnchor * (offset + 1);
            if (y < minY || y > maxY) {
                if (strict) throw Cut.INSTANCE;
                break;
            }
            if (!member(level, cursor.setY(y), profile, hanging)) break;
            offset++;
        }
        int height = sameProfile(level, pos, profile) ? 1 : 0;
        while (height < MAX_COLUMN) {
            int y = pos.getY() + toAnchor * (offset - height);
            if (y < minY || y > maxY) {
                if (strict) throw Cut.INSTANCE;
                break;
            }
            if (!member(level, cursor.setY(y), profile, hanging)) break;
            height++;
        }
        if (submerged(level, pos) && (hanging || submerged(level, cursor.setY(pos.getY() + toAnchor * (offset - Math.max(1, height) + 1))))) return sunk(profile);
        return sanitize(offset, height, hanging, profile.heightScale());
    }

    private static boolean member(BlockGetter level, BlockPos pos, FoliageProfile profile, boolean hanging) {
        return sameProfile(level, pos, profile) && !(hanging && submerged(level, pos));
    }

    public static boolean submerged(BlockGetter level, BlockPos pos) {
        return level.getFluidState(pos).is(FluidTags.WATER);
    }

    private static Segment sunk(FoliageProfile profile) {
        Segment single = sanitize(0, 1, profile.hanging(), profile.heightScale());
        return new Segment(single.offset(), single.height(), single.hanging(), single.localScale(), true);
    }

    @Nullable
    public static BlockPos leafSnowSupport(BlockGetter level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof SnowLayerBlock)) return null;
        BlockState contained = effectiveState(level, pos, state);
        if (contained != state) {
            FoliageProfile profile = FoliageProfiles.get(contained);
            if (profile != null && profile.leaves()) return pos;
        }
        BlockPos below = pos.below();
        FoliageProfile profile = FoliageProfiles.get(effectiveState(level, below));
        return profile != null && profile.leaves() ? below : null;
    }

    private static boolean sameProfile(BlockGetter level, BlockPos pos, FoliageProfile profile) {
        FoliageProfile other = FoliageProfiles.get(effectiveState(level, pos));
        return other != null && other.id().equals(profile.id());
    }

    private static Segment sanitize(int offset, int height, boolean hanging, float localScale) {
        float scale = Float.isFinite(localScale) && localScale > 0.0F ? localScale : 1.0F;
        return new Segment(Math.max(0, offset), Math.max(1, height), hanging, scale);
    }
}
