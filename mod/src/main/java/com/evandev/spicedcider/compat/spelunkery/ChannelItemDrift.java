package com.evandev.spicedcider.compat.spelunkery;

import com.ordana.spelunkery.blocks.ChannelSluiceBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class ChannelItemDrift {
    private static final double SPEED = 0.05;
    private static final double SLUICE_SPEED = 0.0125;
    private static final double CENTERING = 0.15;
    private static final double FLOAT_HEIGHT = 1.1;

    public static void tick(ItemEntity item) {
        if (!ChannelWater.enabled()) return;
        Level level = item.level();
        BlockPos pos = BlockPos.containing(item.getX(), item.getY() - 0.5, item.getZ());
        BlockState state = level.getBlockState(pos);
        if (ChannelWater.level(state) == 0) return;
        double floatY = pos.getY() + FLOAT_HEIGHT;
        if (item.getY() > floatY + 0.45) return;

        Direction flow = ChannelWater.downstream(level, pos, state);
        double speed = state.getBlock() instanceof ChannelSluiceBlock ? SLUICE_SPEED : SPEED;
        double centerX = pos.getX() + 0.5;
        double centerZ = pos.getZ() + 0.5;
        double vx = (centerX - item.getX()) * CENTERING;
        double vz = (centerZ - item.getZ()) * CENTERING;
        if (flow != null) {
            if (flow.getAxis() == Direction.Axis.X) vx = flow.getStepX() * speed;
            else vz = flow.getStepZ() * speed;
        }
        double vy = (floatY - item.getY()) * 0.5 + 0.04;
        item.setDeltaMovement(new Vec3(vx, vy, vz));
    }
}
