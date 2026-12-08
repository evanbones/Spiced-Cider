package com.evandev.spicedcider.content.waterlogging;

import com.evandev.spicedcider.mixin.minecraft.FlowingFluidInvoker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;

public final class BrokenBlockWaterFill {
    private static final ThreadLocal<BlockPos> BREAKING = new ThreadLocal<>();
    private static final AtomicInteger ACTIVE = new AtomicInteger();

    public static boolean breaking(BlockPos pos, BooleanSupplier destroy) {
        BlockPos previous = BREAKING.get();
        BREAKING.set(pos.immutable());
        ACTIVE.incrementAndGet();
        try {
            return destroy.getAsBoolean();
        } finally {
            ACTIVE.decrementAndGet();
            if (previous == null) BREAKING.remove();
            else BREAKING.set(previous);
        }
    }

    public static BlockState fill(Level level, BlockPos pos, BlockState state) {
        if (ACTIVE.get() == 0 || !state.isAir() || !pos.equals(BREAKING.get())) return state;
        FlowingFluidInvoker water = (FlowingFluidInvoker) Fluids.WATER;
        FluidState result = water.spicedcider$getNewLiquid(level, pos, state);
        if (result.isEmpty()) return state;
        if (!result.isSource() && !result.getValue(FlowingFluid.FALLING) && !spreadsInFromSide(water, level, pos, state)) return state;
        return result.createLegacyBlock();
    }

    private static boolean spreadsInFromSide(FlowingFluidInvoker water, Level level, BlockPos pos, BlockState state) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos side = pos.relative(direction);
            BlockState sideState = level.getBlockState(side);
            FluidState sideFluid = sideState.getFluidState();
            if (!sideFluid.getType().isSame(Fluids.WATER)) continue;
            if (!water.spicedcider$canPassThroughWall(direction, level, pos, state, side, sideState)) continue;
            if (sideFluid.isSource()) return true;
            if (!sideFluid.getValue(FlowingFluid.FALLING) && sideFluid.getAmount() <= water.spicedcider$getDropOff(level)) continue;
            BlockPos below = side.below();
            BlockState belowState = level.getBlockState(below);
            if (!water.spicedcider$isWaterHole(level, Fluids.FLOWING_WATER, side, sideState, below, belowState)) return true;
            if (!belowState.getFluidState().getType().isSame(Fluids.WATER) && water.spicedcider$sourceNeighborCount(level, side) >= 3) return true;
        }
        return false;
    }
}
