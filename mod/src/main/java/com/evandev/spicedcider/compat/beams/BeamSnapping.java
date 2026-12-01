package com.evandev.spicedcider.compat.beams;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class BeamSnapping {
    public static final int[] GRID = {0, 2, 4};
    private static final int DEPTH_STEPS = 8;
    private static final double DEPTH_EPSILON = 1.0E-4;

    public static boolean gridEnabled() {
        return SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.beamGridSnapping, false);
    }

    public static int[] snap(int[] uvd, Vec3 hit, BlockPos pos, Direction face) {
        int d = surfaceDepth(hit, pos, face);
        if (!gridEnabled()) return new int[]{uvd[0], uvd[1], d};
        return new int[]{nearest(uvd[0]), nearest(uvd[1]), d};
    }

    public static Vec3 depthOffset(Direction face, int d) {
        double depth = (double) Mth.clamp(d, 0, DEPTH_STEPS) / DEPTH_STEPS - 0.5;
        return switch (face.getAxis()) {
            case X -> new Vec3(depth, 0, 0);
            case Y -> new Vec3(0, depth, 0);
            case Z -> new Vec3(0, 0, depth);
        };
    }

    private static int surfaceDepth(Vec3 hit, BlockPos pos, Direction face) {
        double local = face.getAxis().choose(hit.x - pos.getX(), hit.y - pos.getY(), hit.z - pos.getZ()) * DEPTH_STEPS;
        int d = face.getAxisDirection() == Direction.AxisDirection.POSITIVE
                ? Mth.ceil(local - DEPTH_EPSILON)
                : Mth.floor(local + DEPTH_EPSILON);
        return Mth.clamp(d, 0, DEPTH_STEPS);
    }

    private static int nearest(int value) {
        return value <= 1 ? 0 : value >= 3 ? 4 : 2;
    }
}
