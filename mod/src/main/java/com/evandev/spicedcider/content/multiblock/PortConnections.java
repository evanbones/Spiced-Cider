package com.evandev.spicedcider.content.multiblock;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.create.PipeConnections;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.neoforged.fml.ModList;

public class PortConnections {
    public static final TagKey<Block> CONNECTORS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "port_connectors"));
    private static final boolean CREATE = ModList.get().isLoaded("create");

    public static boolean attached(BlockGetter level, BlockPos pos, Direction side) {
        BlockState state = level.getBlockState(pos.relative(side));
        if (!state.is(CONNECTORS)) return false;
        Direction toward = side.getOpposite();
        BooleanProperty open = PipeBlock.PROPERTY_BY_DIRECTION.get(toward);
        if (state.hasProperty(open)) return state.getValue(open);
        if (state.hasProperty(BlockStateProperties.FACING_HOPPER)) return side == Direction.DOWN || state.getValue(BlockStateProperties.FACING_HOPPER) == toward;
        if (CREATE) {
            Direction.Axis axis = PipeConnections.axis(state);
            if (axis != null) return axis == side.getAxis();
        }
        if (state.hasProperty(BlockStateProperties.FACING)) return state.getValue(BlockStateProperties.FACING) == side;
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) return state.getValue(BlockStateProperties.HORIZONTAL_FACING) == side;
        return true;
    }
}
