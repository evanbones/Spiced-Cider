package com.evandev.spicedcider.client.handlantern;

import com.evandev.spicedcider.compat.polytone.HandLanternCones;
import com.evandev.spicedcider.content.item.HandLanternItem;
import dev.lambdaurora.lambdynlights.api.behavior.DynamicLightBehavior;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class HandLanternLight implements DynamicLightBehavior {
    private static final double HAND_SIDE = 0.3;
    private static final double HAND_DROP = 0.25;
    private static final double LAMP_RISE = 0.25;
    private static final double LAMP_FORWARD = 0.3;
    private static final double BELT_DROP = 0.75;
    private static final double BELT_FORWARD = 0.0;
    private static final double[] RINGS = {0.2, 0.4, 0.6, 0.8, 0.95};
    private static final int[] RING_RAYS = {6, 10, 14, 18, 24};
    private static final int HOLD_TICKS = 6;
    private static final double OVERSHOOT = 0.5;
    private static final double CLOSER_RATE = 0.7;
    private static final double MOVE_THRESHOLD = 0.2;
    private static final double TURN_THRESHOLD = 0.015;
    private static final double LENGTH_THRESHOLD = 0.3;

    private final LivingEntity entity;
    private final double[] current = new double[7];
    private final double[] frame = new double[7];
    private volatile double[] published = new double[7];
    private volatile boolean dirty;
    private volatile boolean pixelDrawn;
    private double length = -1.0;
    private final double[] recent = new double[HOLD_TICKS];
    private int recentIndex;
    private float yawO = Float.NaN;
    private float yawNow;

    public HandLanternLight(LivingEntity entity) {
        this.entity = entity;
    }

    public LivingEntity entity() {
        return this.entity;
    }

    void update() {
        this.yawO = Float.isNaN(this.yawO) ? this.entity.getViewYRot(1.0F) : this.yawNow;
        this.yawNow = this.entity.getViewYRot(1.0F);
        float pitch = this.pitch(1.0F);
        float yaw = this.yaw(1.0F);
        Vec3 eye = this.entity.getEyePosition();
        Vec3 forward = Vec3.directionFromRotation(pitch, yaw);
        Vec3 side = Vec3.directionFromRotation(0.0F, yaw + 90.0F);
        Vec3 up = side.cross(forward);

        double target = this.cast(eye, forward);
        for (int ring = 0; ring < RINGS.length && target < HandLanternCone.RANGE; ring++) {
            int rays = RING_RAYS[ring];
            double offset = ring % 2 == 1 ? Math.PI / rays : 0.0;
            for (int i = 0; i < rays && target < HandLanternCone.RANGE; i++) {
                double angle = Math.PI * 2.0 * i / rays + offset;
                target = Math.max(target, this.cast(eye, ringRay(forward, side, up, angle, RINGS[ring])));
            }
        }
        target = Math.min(HandLanternCone.RANGE, target + OVERSHOOT);
        this.recent[this.recentIndex] = target;
        this.recentIndex = (this.recentIndex + 1) % HOLD_TICKS;
        for (double held : this.recent) {
            target = Math.max(target, held);
        }
        if (this.length < 0.0 || target > this.length) {
            this.length = target;
        } else {
            this.length += (target - this.length) * CLOSER_RATE;
        }

        this.fill(this.current, eye, pitch, yaw);
        boolean pixel = HandLanternCone.pixelCone;
        if (pixel != this.pixelDrawn) {
            this.pixelDrawn = pixel;
            this.published = this.current.clone();
            this.dirty = true;
        } else if (this.movedFrom(this.published, pixel)) {
            this.published = this.current.clone();
            this.dirty = true;
        }
    }

    private static Vec3 ringRay(Vec3 forward, Vec3 side, Vec3 up, double angle, double ring) {
        double spread = HandLanternCone.SPREAD * ring;
        return forward.add(side.scale(Math.cos(angle) * spread)).add(up.scale(Math.sin(angle) * spread)).normalize();
    }

    private void fill(double[] out, Vec3 eye, float pitch, float yaw) {
        Vec3 forward = Vec3.directionFromRotation(pitch, yaw);
        if (HandLanternItem.holdsLit(this.entity)) {
            Vec3 side = Vec3.directionFromRotation(0.0F, yaw + 90.0F);
            double hand = HAND_SIDE * this.handSign();
            out[0] = eye.x + side.x * hand;
            out[1] = eye.y - HAND_DROP;
            out[2] = eye.z + side.z * hand;
        } else if (HandLanternItem.wearsLit(this.entity)) {
            Vec3 ahead = Vec3.directionFromRotation(0.0F, yaw);
            out[0] = eye.x + ahead.x * LAMP_FORWARD;
            out[1] = eye.y + LAMP_RISE;
            out[2] = eye.z + ahead.z * LAMP_FORWARD;
        } else {
            Vec3 ahead = Vec3.directionFromRotation(0.0F, yaw);
            out[0] = eye.x + ahead.x * BELT_FORWARD;
            out[1] = eye.y - BELT_DROP;
            out[2] = eye.z + ahead.z * BELT_FORWARD;
        }
        out[3] = forward.x;
        out[4] = forward.y;
        out[5] = forward.z;
        out[6] = this.length;
    }

    private float pitch(float partialTick) {
        if (this.entity instanceof ArmorStand stand) return stand.getHeadPose().getX();
        return this.entity.getViewXRot(partialTick);
    }

    private float yaw(float partialTick) {
        if (this.entity instanceof ArmorStand stand) return Mth.rotLerp(partialTick, stand.yRotO, stand.getYRot()) + stand.getHeadPose().getY();
        if (this.entity instanceof LocalPlayer || Float.isNaN(this.yawO)) return this.entity.getViewYRot(partialTick);
        return Mth.rotLerp(partialTick, this.yawO, this.yawNow);
    }

    private double handSign() {
        boolean mainHand = HandLanternItem.isLit(this.entity.getMainHandItem());
        boolean rightArm = this.entity.getMainArm() == HumanoidArm.RIGHT;
        return mainHand == rightArm ? 1.0 : -1.0;
    }

    private boolean movedFrom(double[] previous, boolean positionOnly) {
        for (int i = 0; i < 3; i++) {
            if (Math.abs(this.current[i] - previous[i]) > MOVE_THRESHOLD) return true;
            if (!positionOnly && Math.abs(this.current[i + 3] - previous[i + 3]) > TURN_THRESHOLD) return true;
        }
        if (positionOnly) return false;
        return Math.abs(this.current[6] - previous[6]) > LENGTH_THRESHOLD;
    }

    private double cast(Vec3 from, Vec3 direction) {
        Vec3 to = from.add(direction.scale(HandLanternCone.RANGE));
        Level level = this.entity.level();
        return BlockGetter.traverseBlocks(from, to, level, (getter, pos) -> {
            BlockState state = getter.getBlockState(pos);
            if (!state.isSolidRender(getter, pos)) return null;
            return new AABB(pos).clip(from, to).map(hit -> hit.distanceTo(from)).orElse(0.0);
        }, getter -> HandLanternCone.RANGE);
    }

    public void tint(float partialTick) {
        if (this.length < 0.0) return;
        if (!HandLanternItem.castsLight(this.entity)) {
            this.untint();
            return;
        }
        this.fill(this.frame, this.entity.getEyePosition(partialTick), this.pitch(partialTick), this.yaw(partialTick));
        HandLanternCones.set(this, this.frame);
    }

    public void untint() {
        HandLanternCones.remove(this);
    }

    @Override
    public double lightAtPos(BlockPos pos, double falloffRatio) {
        double[] cone = this.published;
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.5;
        double z = pos.getZ() + 0.5;
        double aura = HandLanternCone.aura(x, y, z, cone);
        if (this.pixelDrawn) return aura;
        return Math.max(aura, HandLanternCone.light(x, y, z, cone));
    }

    @Override
    public BoundingBox getBoundingBox() {
        double[] cone = this.published;
        double reach = cone[6] + HandLanternCone.END_FADE;
        double endRadius = HandLanternCone.BASE_RADIUS + reach * HandLanternCone.SPREAD;
        int[] bounds = new int[6];
        for (int axis = 0; axis < 3; axis++) {
            double apex = cone[axis];
            double direction = cone[axis + 3];
            double end = apex + direction * reach;
            double endExtent = endRadius * Math.sqrt(Math.max(0.0, 1.0 - direction * direction));
            bounds[axis] = Mth.floor(Math.min(apex - HandLanternCone.AURA_RADIUS, end - endExtent));
            bounds[axis + 3] = Mth.ceil(Math.max(apex + HandLanternCone.AURA_RADIUS, end + endExtent));
        }
        return new BoundingBox(bounds[0], bounds[1], bounds[2], bounds[3], bounds[4], bounds[5]);
    }

    @Override
    public boolean hasChanged() {
        if (!this.dirty) return false;
        this.dirty = false;
        return true;
    }

    @Override
    public boolean isRemoved() {
        return this.entity.isRemoved();
    }
}
