package com.evandev.spicedcider.compat.particular;

import com.leclowndu93150.particular.api.ParticularApi;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;

public final class SubmergedCascades {
    private static final int MAX_COLUMN = 16;

    public static void register() {
        ParticularApi.addCascadeFilter(SubmergedCascades::exposed);
    }

    private static boolean exposed(Level level, BlockPos pos) {
        BlockPos.MutableBlockPos column = pos.mutable();
        BlockPos.MutableBlockPos side = new BlockPos.MutableBlockPos();
        for (int i = 0; i < MAX_COLUMN; i++) {
            column.move(Direction.UP);
            FluidState fluid = level.getFluidState(column);
            if (fluid.isEmpty()) return i > 0 && level.getBlockState(column).isAir();
            if (!fluid.is(FluidTags.WATER) || fluid.isSource() || !fluid.getValue(FlowingFluid.FALLING)) return false;
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                side.setWithOffset(column, direction);
                if (level.getBlockState(side).isAir()) return true;
            }
        }
        return false;
    }

    public static boolean submerged(Level level, double x, double y, double z) {
        BlockPos pos = BlockPos.containing(x, y, z);
        if (!level.getFluidState(pos).is(FluidTags.WATER) || !level.getFluidState(pos.above()).is(FluidTags.WATER)) return false;
        BlockPos.MutableBlockPos side = new BlockPos.MutableBlockPos();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            side.setWithOffset(pos, direction);
            if (level.getBlockState(side).isAir()) return false;
        }
        return true;
    }
}
