package com.evandev.spicedcider.compat.getoverit;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import kobber.getoverit.api.ClimbingState;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.fml.ModList;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class LedgeClimb {
    private static final double MIN_LEDGE = 1.3;
    private static final double MAX_LEDGE = 2.6;
    private static final double WALL_PROBE = 0.1;
    private static final double COLUMN_HEIGHT = 2.8;
    private static final double TOP_TOLERANCE = 0.1;
    private static final double BODY_REACH = 1.0;
    private static final double LEDGE_PROBE = 0.25;

    private static double lastGroundY = Double.NaN;
    private static boolean jumpHeld;
    private static boolean jumpedSinceGround;
    private static double climbTop = Double.NaN;

    public static boolean reworked() {
        return SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.ledgeClimbRework, false);
    }

    public static void tick(Player player, boolean jumping) {
        if (!Double.isNaN(climbTop)) {
            if (player.getY() >= climbTop - TOP_TOLERANCE) {
                LedgeClimbNet.sendClimb();
                climbTop = Double.NaN;
            } else if (player.onGround() && !ClimbingState.isClimbing(player)) {
                climbTop = Double.NaN;
            }
        }
        if (player.onGround()) {
            lastGroundY = player.getY();
            if (!jumping) jumpedSinceGround = false;
        }
        if (jumping && !jumpHeld) jumpedSinceGround = true;
        jumpHeld = jumping;
    }

    public static boolean allowStart(Player player) {
        if (!SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.ledgeClimbing, true)) return false;
        if (ModList.get().isLoaded("modest_meals") && !LedgeClimbStamina.canClimb(player)) return false;
        if (!reworked()) return true;
        if (!jumpHeld && !jumpedSinceGround) return false;
        return !Double.isNaN(ledgeTop(player));
    }

    public static boolean ledgeReachable(Player player) {
        double top = ledgeTop(player);
        if (Double.isNaN(top)) return false;
        AABB box = player.getBoundingBox();
        AABB standing = box.move(0.0, top - box.minY + 1.0E-3, 0.0).move(facing(player).scale(LEDGE_PROBE));
        return player.level().noCollision(player, standing);
    }

    private static double ledgeTop(Player player) {
        if (Double.isNaN(lastGroundY)) return Double.NaN;
        AABB box = player.getBoundingBox();
        AABB front = box.move(facing(player).scale(WALL_PROBE));
        double top = wallTop(player.level(), player, front.setMaxY(box.minY + COLUMN_HEIGHT), box.minY);
        if (Double.isNaN(top)) return Double.NaN;
        double ledge = top - lastGroundY;
        return ledge >= MIN_LEDGE && ledge <= MAX_LEDGE ? top : Double.NaN;
    }

    public static void started(Player player) {
        if (SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.ledgeClimbStamina, false) && Double.isNaN(climbTop)) {
            double top = ledgeTop(player);
            climbTop = Double.isNaN(top) ? lastGroundY + MIN_LEDGE : top;
        }
    }

    private static Vec3 facing(Player player) {
        float yaw = player.getYRot() * ((float) Math.PI / 180.0F);
        return new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));
    }

    private static double wallTop(Level level, Player player, AABB column, double feet) {
        List<VoxelShape> shapes = new ArrayList<>();
        for (VoxelShape shape : level.getBlockCollisions(player, column)) {
            if (!shape.isEmpty()) shapes.add(shape);
        }
        if (shapes.isEmpty()) return Double.NaN;
        shapes.sort(Comparator.comparingDouble(shape -> shape.min(Direction.Axis.Y)));
        double top = Double.NaN;
        for (VoxelShape shape : shapes) {
            double min = shape.min(Direction.Axis.Y);
            if (min > (Double.isNaN(top) ? feet + BODY_REACH : top + 1.0E-4)) break;
            top = Double.isNaN(top) ? shape.max(Direction.Axis.Y) : Math.max(top, shape.max(Direction.Axis.Y));
        }
        return top;
    }
}
