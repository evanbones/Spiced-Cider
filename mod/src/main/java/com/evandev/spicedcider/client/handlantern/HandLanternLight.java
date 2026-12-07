package com.evandev.spicedcider.client.handlantern;

import com.evandev.spicedcider.compat.polytone.HandLanternTint;
import dev.lambdaurora.lambdynlights.api.behavior.DynamicLightBehavior;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class HandLanternLight implements DynamicLightBehavior {
    private static final double RADIUS = 10.0;
    private static final double DEPTH = 50.0;
    private static final double THROW = 16.0;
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
    private static final double SPOT_MIN_RADIUS = 2.5;
    private static final double SPOT_SHARE = 0.6;
    private static final double SPOT_PAST_HIT = 0.75;

    private final LivingEntity entity;
    private double lastX;
    private double lastY;
    private double lastZ;
    private float lastPitch;
    private float lastYaw;
    private Vec3 forward = Vec3.ZERO;
    private Vec3 side = Vec3.ZERO;
    private Vec3 up = Vec3.ZERO;
    private double reach = REACH;
    private Vec3 spot;
    private double spotRadius;
    private double spotLevel;
    private final Object[] tintKeys = {new Object(), new Object(), new Object()};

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

    private boolean aim() {
        Vec3 eye = this.entity.getEyePosition();
        BlockHitResult hit = this.entity.level().clip(new ClipContext(eye, eye.add(this.forward.scale(REACH)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.entity));
        Vec3 spot = null;
        double reach = REACH;
        if (hit.getType() != HitResult.Type.MISS) {
            double distance = hit.getLocation().distanceTo(eye);
            reach = distance + SPOT_PAST_HIT;
            spot = hit.getLocation().add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(0.5));
            this.spotRadius = Math.max(SPOT_MIN_RADIUS, coneRadius(distance) * SPOT_SHARE);
            this.spotLevel = intensity(Math.max(distance, NEAR_FADE)) * (1.0 - smooth((distance - REACH + TAIL) / TAIL));
        }
        boolean changed = reach != this.reach || (spot == null ? this.spot != null : !spot.equals(this.spot));
        this.reach = reach;
        this.spot = spot;
        return changed;
    }

    private static double coneRadius(double along) {
        return Math.max(MIN_RADIUS * Math.min(1.0, along / WIDEN), RADIUS * (along + APEX_OFFSET) / DEPTH);
    }

    private static double intensity(double along) {
        return Math.min(15.0, Math.pow(THROW / along, 1.5) * 15.0);
    }

    public void tint() {
        Vec3 eye = this.entity.getEyePosition();
        Vec3 spot = this.spot;
        double end = spot != null ? this.reach - SPOT_PAST_HIT : REACH;
        for (int i = 0; i < this.tintKeys.length; i++) {
            double along = end * (i + 1) / this.tintKeys.length;
            boolean last = i == this.tintKeys.length - 1;
            Vec3 pos = last && spot != null ? spot : eye.add(this.forward.scale(along));
            double radius = last && spot != null ? Math.max(coneRadius(along), this.spotRadius) : coneRadius(along);
            HandLanternTint.set(this.tintKeys[i], pos, (float) radius + 2.0F);
        }
    }

    public void untint() {
        for (Object key : this.tintKeys) HandLanternTint.remove(key);
    }

    @Override
    public double lightAtPos(BlockPos pos, double falloffRatio) {
        double dx = pos.getX() + 0.5 - this.entity.getX();
        double dy = pos.getY() + 0.5 - this.entity.getEyeY();
        double dz = pos.getZ() + 0.5 - this.entity.getZ();
        return Math.max(this.beam(dx, dy, dz), this.spot(pos));
    }

    private double beam(double dx, double dy, double dz) {
        double along = dx * this.forward.x + dy * this.forward.y + dz * this.forward.z;
        if (along <= 0.0 || along >= this.reach) return 0.0;
        double radial = Math.sqrt(Math.max(0.0, dx * dx + dy * dy + dz * dz - along * along));
        double coneRadius = coneRadius(along);
        double edge = Math.max(MIN_EDGE, coneRadius * EDGE_SHARE);
        double rim = 1.0 - smooth((radial - coneRadius + edge) / edge);
        double tail = 1.0 - smooth((along - REACH + TAIL) / TAIL);
        double weight = rim * tail * smooth(along / NEAR_FADE);
        if (weight <= 0.0) return 0.0;
        return weight * intensity(along);
    }

    private double spot(BlockPos pos) {
        Vec3 spot = this.spot;
        if (spot == null) return 0.0;
        double distance = Math.sqrt(spot.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5));
        return this.spotLevel * (1.0 - smooth(distance / this.spotRadius));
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
        this.orient();
        boolean aimChanged = this.aim();
        if (!aimChanged && Math.abs(this.entity.getX() - this.lastX) < MOVE_THRESHOLD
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
        return true;
    }

    @Override
    public boolean isRemoved() {
        return this.entity.isRemoved();
    }
}
