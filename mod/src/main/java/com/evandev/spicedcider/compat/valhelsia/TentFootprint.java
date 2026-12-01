package com.evandev.spicedcider.compat.valhelsia;

import com.stal111.valhelsia_structures.common.block.ExplorersTentBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

public class TentFootprint {
    private static final double HALF_LENGTH = 1.1875;
    private static final double HALF_WIDTH = 1.446;
    private static final double TOLERANCE = 0.05;
    private static final int HEIGHT = 2;

    public static boolean overlapsTent(BlockGetter level, BlockPos pos, Direction facing) {
        boolean alongX = facing.getAxis() == Direction.Axis.X;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -HEIGHT; dy <= HEIGHT; dy++) {
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    cursor.setWithOffset(pos, dx, dy, dz);
                    BlockState state = level.getBlockState(cursor);
                    if (!(state.getBlock() instanceof ExplorersTentBlock)) continue;
                    boolean otherAlongX = state.getValue(ExplorersTentBlock.FACING).getAxis() == Direction.Axis.X;
                    double reachX = halfX(alongX) + halfX(otherAlongX) - TOLERANCE;
                    double reachZ = halfZ(alongX) + halfZ(otherAlongX) - TOLERANCE;
                    if (Math.abs(dx) < reachX && Math.abs(dz) < reachZ) return true;
                }
            }
        }
        return false;
    }

    private static double halfX(boolean alongX) {
        return alongX ? HALF_LENGTH : HALF_WIDTH;
    }

    private static double halfZ(boolean alongX) {
        return alongX ? HALF_WIDTH : HALF_LENGTH;
    }
}
