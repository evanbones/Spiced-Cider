package com.evandev.spicedcider.compat.nomansland.tap;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.capabilities.Capabilities;

public class TapSources {
    public static boolean hasTank(Level level, BlockPos pos, BlockState state) {
        return state.hasBlockEntity() && Capabilities.FluidHandler.BLOCK.getCapability(level, pos, state, null, null) != null;
    }

    public static BlockState withoutHiddenWater(Level level, BlockPos pos, BlockState state) {
        if (!state.hasProperty(BlockStateProperties.WATERLOGGED) || !state.getValue(BlockStateProperties.WATERLOGGED)) return state;
        return hasTank(level, pos, state) ? state.setValue(BlockStateProperties.WATERLOGGED, false) : state;
    }
}
