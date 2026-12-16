package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.compat.amendments.PixelSigns;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.EnumMap;
import java.util.Map;

@Mixin(WallSignBlock.class)
public class WallSignModelShapeMixin {
    @Unique
    private static final double spicedcider$THICKNESS = 5.0D / 3.0D;
    @Unique
    private static final double spicedcider$BOTTOM = 13.0D / 3.0D;
    @Unique
    private static final double spicedcider$TOP = 37.0D / 3.0D;
    @Unique
    private static final double spicedcider$BLOCK = 16.0D;

    @Unique
    private static final Map<Direction, VoxelShape> spicedcider$SHAPES = spicedcider$buildShapes(spicedcider$THICKNESS, spicedcider$BOTTOM, spicedcider$TOP);
    @Unique
    private static final Map<Direction, VoxelShape> spicedcider$PIXEL_SHAPES = spicedcider$buildShapes(2.0D, 4.0D, 13.0D);

    @Unique
    private static Map<Direction, VoxelShape> spicedcider$buildShapes(double thickness, double bottom, double top) {
        Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            shapes.put(facing, spicedcider$plateBehind(facing, thickness, bottom, top));
        }
        return shapes;
    }

    @Unique
    private static VoxelShape spicedcider$plateBehind(Direction facing, double thickness, double bottom, double top) {
        Direction wall = facing.getOpposite();
        double minX = wall.getStepX() > 0 ? spicedcider$BLOCK - thickness : 0.0D;
        double maxX = wall.getStepX() < 0 ? thickness : spicedcider$BLOCK;
        double minZ = wall.getStepZ() > 0 ? spicedcider$BLOCK - thickness : 0.0D;
        double maxZ = wall.getStepZ() < 0 ? thickness : spicedcider$BLOCK;
        return Block.box(minX, bottom, minZ, maxX, top, maxZ);
    }

    @ModifyReturnValue(method = "getShape", at = @At("RETURN"))
    private VoxelShape spicedcider$modelAccurateWallShape(VoxelShape original, BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (!SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.accurateSignHitboxes, true) || !state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return original;
        }
        VoxelShape shape = (PixelSigns.isPixelConsistent(state) ? spicedcider$PIXEL_SHAPES : spicedcider$SHAPES).get(state.getValue(BlockStateProperties.HORIZONTAL_FACING));
        return shape == null ? original : shape;
    }
}
