package com.evandev.spicedcider.client.handlantern;

import dev.lambdaurora.lambdynlights.api.behavior.DynamicLightBehavior;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class HandLanternLight implements DynamicLightBehavior {
    private static final double RADIUS = 8.0;
    private static final double DEPTH = 20.0;
    private static final double HALF_DEPTH = DEPTH * 0.5;
    private static final double APEX_OFFSET = 3.0;
    private static final double AXIS_OFFSET = HALF_DEPTH - APEX_OFFSET;
    private static final double REACH = DEPTH - APEX_OFFSET;
    private static final double MIN_RADIUS = 6.0;
    private static final double MIN_EDGE = 5.0;
    private static final double EDGE_SHARE = 0.85;
    private static final double WIDEN = 4.0;
    private static final double NEAR_FADE = 2.5;
    private static final double TAIL = 3.0;
    private static final double MOVE_THRESHOLD = 0.1;
    private static final float TURN_THRESHOLD = 0.1F;

    private final LivingEntity entity;
    private double lastX;
    private double lastY;
    private double lastZ;
    private float lastPitch;
    private float lastYaw;
    private Vec3 forward = Vec3.ZERO;
    private Vec3 side = Vec3.ZERO;
    private Vec3 up = Vec3.ZERO;

    public HandLanternLight(LivingEntity entity) {
        this.entity = entity;
        this.orient();
    }

    public LivingEntity entity() {
        return this.entity;
    }

    private void orient() {
        this.forward = Vec3.directionFromRotation(this.entity.getXRot(), this.entity.getYRot());
        this.side = Vec3.directionFromRotation(0.0F, this.entity.getYRot() + 90.0F);
        this.up = this.forward.cross(this.side);
    }

    @Override
    public double lightAtPos(BlockPos pos, double falloffRatio) {
        double dx = pos.getX() + 0.5 - this.entity.getX();
        double dy = pos.getY() + 0.5 - this.entity.getEyeY();
        double dz = pos.getZ() + 0.5 - this.entity.getZ();
        double along = dx * this.forward.x + dy * this.forward.y + dz * this.forward.z;
        if (along <= 0.0 || along >= REACH) return 0.0;
        double radial = Math.sqrt(Math.max(0.0, dx * dx + dy * dy + dz * dz - along * along));
        double coneRadius = Math.max(MIN_RADIUS * Math.min(1.0, along / WIDEN), RADIUS * (along + APEX_OFFSET) / DEPTH);
        double edge = Math.max(MIN_EDGE, coneRadius * EDGE_SHARE);
        double rim = 1.0 - smooth((radial - coneRadius + edge) / edge);
        double tail = 1.0 - smooth((along - REACH + TAIL) / TAIL);
        double weight = rim * tail * smooth(along / NEAR_FADE);
        if (weight <= 0.0) return 0.0;
        return weight * Math.min(15.0, DEPTH / Math.pow(along, 1.5) * 15.0);
    }

    private static double smooth(double t) {
        t = Mth.clamp(t, 0.0, 1.0);
        return t * t * (3.0 - 2.0 * t);
    }

    @Override
    public BoundingBox getBoundingBox() {
        this.orient();
        double centreAlong = AXIS_OFFSET;
        double cx = this.entity.getX() + this.forward.x * centreAlong;
        double cy = this.entity.getEyeY() + this.forward.y * centreAlong;
        double cz = this.entity.getZ() + this.forward.z * centreAlong;
        double hx = HALF_DEPTH * Math.abs(this.forward.x) + RADIUS * (Math.abs(this.side.x) + Math.abs(this.up.x));
        double hy = HALF_DEPTH * Math.abs(this.forward.y) + RADIUS * (Math.abs(this.side.y) + Math.abs(this.up.y));
        double hz = HALF_DEPTH * Math.abs(this.forward.z) + RADIUS * (Math.abs(this.side.z) + Math.abs(this.up.z));
        return new BoundingBox(
                Mth.floor(cx - hx), Mth.floor(cy - hy), Mth.floor(cz - hz),
                Mth.ceil(cx + hx), Mth.ceil(cy + hy), Mth.ceil(cz + hz));
    }

    @Override
    public boolean hasChanged() {
        if (Math.abs(this.entity.getX() - this.lastX) < MOVE_THRESHOLD
                && Math.abs(this.entity.getY() - this.lastY) < MOVE_THRESHOLD
                && Math.abs(this.entity.getZ() - this.lastZ) < MOVE_THRESHOLD
                && Math.abs(this.entity.getXRot() - this.lastPitch) < TURN_THRESHOLD
                && Math.abs(this.entity.getYRot() - this.lastYaw) < TURN_THRESHOLD) {
            return false;
        }
        this.lastX = this.entity.getX();
        this.lastY = this.entity.getY();
        this.lastZ = this.entity.getZ();
        this.lastPitch = this.entity.getXRot();
        this.lastYaw = this.entity.getYRot();
        this.orient();
        return true;
    }

    @Override
    public boolean isRemoved() {
        return this.entity.isRemoved();
    }
}
