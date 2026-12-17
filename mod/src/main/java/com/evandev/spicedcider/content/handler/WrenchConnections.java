package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class WrenchConnections {
    private static final double POST_RADIUS = 0.2;

    @Nullable
    public static InteractionResult use(UseOnContext context) {
        if (!SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.wrenchConnections, false)) return null;
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof CrossCollisionBlock) && !(state.getBlock() instanceof WallBlock)) return null;
        Direction facing = context.getPlayer() == null ? context.getHorizontalDirection() : context.getPlayer().getDirection();
        BlockState toggled = toggle(state, side(context.getClickLocation(), pos, context.getClickedFace(), facing));
        if (toggled == null) return null;
        if (!level.isClientSide) {
            level.setBlock(pos, toggled, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            level.playSound(null, pos, state.getSoundType(level, pos, context.getPlayer()).getPlaceSound(), SoundSource.BLOCKS, 0.6F, 1.2F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    private static Direction side(Vec3 hit, BlockPos pos, @Nullable Direction face, Direction facing) {
        double dx = hit.x - (pos.getX() + 0.5);
        double dz = hit.z - (pos.getZ() + 0.5);
        if (Math.abs(dx) < POST_RADIUS && Math.abs(dz) < POST_RADIUS) {
            if (face == Direction.UP) return null;
            return face != null && face.getAxis().isHorizontal() ? face : facing;
        }
        return Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? Direction.EAST : Direction.WEST) : (dz > 0 ? Direction.SOUTH : Direction.NORTH);
    }

    @Nullable
    private static BlockState toggle(BlockState state, @Nullable Direction side) {
        if (state.getBlock() instanceof WallBlock) {
            if (side == null) return state.cycle(WallBlock.UP);
            EnumProperty<WallSide> property = switch (side) {
                case NORTH -> WallBlock.NORTH_WALL;
                case SOUTH -> WallBlock.SOUTH_WALL;
                case EAST -> WallBlock.EAST_WALL;
                default -> WallBlock.WEST_WALL;
            };
            return state.hasProperty(property) ? state.cycle(property) : null;
        }
        if (side == null) return null;
        BooleanProperty property = PipeBlock.PROPERTY_BY_DIRECTION.get(side);
        return property != null && state.hasProperty(property) ? state.cycle(property) : null;
    }
}
