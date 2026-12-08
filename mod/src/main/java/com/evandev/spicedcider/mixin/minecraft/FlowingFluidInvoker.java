package com.evandev.spicedcider.mixin.minecraft;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(FlowingFluid.class)
public interface FlowingFluidInvoker {
    @Invoker("getNewLiquid")
    FluidState spicedcider$getNewLiquid(Level level, BlockPos pos, BlockState state);

    @Invoker("getDropOff")
    int spicedcider$getDropOff(LevelReader level);

    @Invoker("canPassThroughWall")
    boolean spicedcider$canPassThroughWall(Direction direction, BlockGetter level, BlockPos pos, BlockState state, BlockPos spreadPos, BlockState spreadState);

    @Invoker("isWaterHole")
    boolean spicedcider$isWaterHole(BlockGetter level, Fluid fluid, BlockPos pos, BlockState state, BlockPos spreadPos, BlockState spreadState);

    @Invoker("sourceNeighborCount")
    int spicedcider$sourceNeighborCount(LevelReader level, BlockPos pos);
}
