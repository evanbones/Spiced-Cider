package com.evandev.spicedcider.content.water;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

public final class WaterItemDrift {
    public static final double SPEED = 0.05;
    private static final double CENTERING = 0.15;
    private static final double CARDINAL = 0.9;

    public static boolean enabled() {
        return SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.gentleWaterCurrents, false);
    }

    public static Vec3 apply(ItemEntity item, Vec3 motion) {
        if (!enabled() || !item.isInWater()) return motion;
        Level level = item.level();
        BlockPos pos = BlockPos.containing(item.getX(), item.getY() + 0.05, item.getZ());
        FluidState fluid = level.getFluidState(pos);
        if (!fluid.is(FluidTags.WATER)) {
            pos = pos.below();
            fluid = level.getFluidState(pos);
            if (!fluid.is(FluidTags.WATER)) return motion;
        }
        if (fluid.isSource() || fluid.hasProperty(FlowingFluid.FALLING) && fluid.getValue(FlowingFluid.FALLING)) return motion;
        Vec3 flow = fluid.getFlow(level, pos);
        double fx = flow.x;
        double fz = flow.z;
        double length = Math.sqrt(fx * fx + fz * fz);
        if (length < 1.0E-4 || flow.y < -0.5) return motion;
        fx /= length;
        fz /= length;
        double vx = fx * SPEED;
        double vz = fz * SPEED;
        if (Math.abs(fx) > CARDINAL) {
            vx = Math.signum(fx) * SPEED;
            vz = (pos.getZ() + 0.5 - item.getZ()) * CENTERING;
        } else if (Math.abs(fz) > CARDINAL) {
            vz = Math.signum(fz) * SPEED;
            vx = (pos.getX() + 0.5 - item.getX()) * CENTERING;
        }
        Vec3 drift = new Vec3(vx, motion.y, vz);
        item.setDeltaMovement(drift);
        return drift;
    }
}
