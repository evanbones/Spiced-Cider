package com.evandev.spicedcider.client.windfx.streak;

import com.evandev.spicedcider.client.windfx.streak.StreakTuning.Path;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class StreakWorld {
    private static final BlockPos.MutableBlockPos CURSOR = new BlockPos.MutableBlockPos();
    private static final double[] POINTS = new double[(Path.SEGMENTS + 1) * 3];

    static int surface(ClientLevel level, double x, double z) {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z));
    }

    static boolean openAir(ClientLevel level, double x, double y, double z, double clearance) {
        int bx = Mth.floor(x);
        int bz = Mth.floor(z);
        if (!level.hasChunk(bx >> 4, bz >> 4)) return false;
        if (y + 0.08 < surface(level, x, z) + clearance) return false;
        int by = Mth.floor(y);
        CURSOR.set(bx, by, bz);
        BlockState state = level.getBlockState(CURSOR);
        if (!state.getFluidState().isEmpty() || level.getBrightness(LightLayer.SKY, CURSOR) < 15) return false;
        return !solidAt(state.getCollisionShape(level, CURSOR), x - bx, y - by, z - bz);
    }

    static boolean inWater(ClientLevel level, double x, double y, double z) {
        CURSOR.set(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        return level.getFluidState(CURSOR).is(FluidTags.WATER);
    }

    static double raise(ClientLevel level, double x, double y, double z, double clearance) {
        double raised = Math.max(y, surface(level, x, z) + clearance);
        int bx = Mth.floor(x);
        int by = Mth.floor(raised);
        int bz = Mth.floor(z);
        CURSOR.set(bx, by, bz);
        VoxelShape shape = level.getBlockState(CURSOR).getCollisionShape(level, CURSOR);
        if (!solidAt(shape, x - bx, raised - by, z - bz)) return raised;
        return Math.max(raised, by + shape.max(Direction.Axis.Y) + clearance);
    }

    static boolean unobstructed(ClientLevel level, double ax, double ay, double az, double bx, double by, double bz) {
        ClipContext ray = new ClipContext(new Vec3(ax, ay, az), new Vec3(bx, by, bz),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.WATER, CollisionContext.empty());
        return level.clip(ray).getType() == HitResult.Type.MISS;
    }

    static boolean bodyFits(ClientLevel level, WindStreak streak, double bx, double by, double bz, double time) {
        streak.shape.trace(bx, by, bz, streak.dirX, streak.dirZ, streak.turbulence, time, POINTS);
        for (int i = 3; i < POINTS.length; i += 3) {
            if (!openAir(level, POINTS[i], POINTS[i + 1], POINTS[i + 2], 0.0)) return false;
        }
        for (int i = 3; i < POINTS.length; i += 3) {
            if (!unobstructed(level, POINTS[i - 3], POINTS[i - 2], POINTS[i - 1], POINTS[i], POINTS[i + 1], POINTS[i + 2])) return false;
        }
        return true;
    }

    private static boolean solidAt(VoxelShape shape, double lx, double ly, double lz) {
        if (shape.isEmpty() || !shape.bounds().contains(lx, ly, lz)) return false;
        for (AABB box : shape.toAabbs()) {
            if (box.contains(lx, ly, lz)) return true;
        }
        return false;
    }
}
