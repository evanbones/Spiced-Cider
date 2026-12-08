package com.evandev.spicedcider.client.handlantern;

import com.evandev.spicedcider.compat.polytone.HandLanternTint;
import dev.lambdaurora.lambdynlights.api.behavior.DynamicLightBehavior;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class HandLanternLight implements DynamicLightBehavior {
    private static final double REACH = 32.0;
    private static final double SIDE_SPREAD = 0.12;
    private static final double AURA_LEVEL = 7.0;
    private static final double AURA_DROP = 0.5;
    private static final double SPOT_PULLBACK = 1.0;
    private static final double SPOT_NEAR = 4.0;
    private static final double SPOT_FALLOFF = 0.2;
    private static final int PATH_COUNT = 4;
    private static final double PATH_SPACING = 7.0;
    private static final double PATH_LEVEL = 7.0;
    private static final double PATH_FADE = 3.0;
    private static final double CLOSER_RATE = 0.7;
    private static final double FARTHER_RATE = 0.4;
    private static final double LEVEL_RATE = 0.35;
    private static final double MOVE_THRESHOLD = 0.15;
    private static final double LEVEL_THRESHOLD = 0.1;
    private static final double TINT_MARGIN = 0.5;
    private static final int SPHERES = PATH_COUNT + 2;

    private final LivingEntity entity;
    private final Object[] tintKeys = new Object[SPHERES];
    private final double[] current = new double[SPHERES * 4];
    private volatile double[] published = new double[SPHERES * 4];
    private volatile boolean dirty;
    private boolean tinted;
    private double distance = -1.0;
    private double spotLevel;

    public HandLanternLight(LivingEntity entity) {
        this.entity = entity;
        for (int i = 0; i < SPHERES; i++) this.tintKeys[i] = new Object();
    }

    public LivingEntity entity() {
        return this.entity;
    }

    void update() {
        Vec3 eye = this.entity.getEyePosition();
        Vec3 forward = Vec3.directionFromRotation(this.entity.getXRot(), this.entity.getYRot());
        Vec3 side = Vec3.directionFromRotation(0.0F, this.entity.getYRot() + 90.0F);
        Vec3 up = forward.cross(side);

        double centre = this.cast(eye, forward);
        double sum = centre * 2.0;
        double hits = centre < REACH ? 2.0 : 0.0;
        Vec3[] offsets = {side, side.reverse(), up, up.reverse()};
        for (Vec3 offset : offsets) {
            double d = this.cast(eye, forward.add(offset.scale(SIDE_SPREAD)).normalize());
            sum += d;
            if (d < REACH) hits += 1.0;
        }
        double target = sum / 6.0;
        if (this.distance < 0.0) {
            this.distance = target;
        } else {
            this.distance += (target - this.distance) * (target < this.distance ? CLOSER_RATE : FARTHER_RATE);
        }
        double levelTarget = spotIntensity(this.distance) * hits / 6.0;
        this.spotLevel += (levelTarget - this.spotLevel) * LEVEL_RATE;

        this.put(0, eye.x, eye.y - AURA_DROP, eye.z, AURA_LEVEL);
        for (int i = 1; i <= PATH_COUNT; i++) {
            double along = i * PATH_SPACING;
            double fade = smooth((this.distance - SPOT_PULLBACK - along) / PATH_FADE);
            Vec3 pos = eye.add(forward.scale(along));
            this.put(i, pos.x, pos.y, pos.z, PATH_LEVEL * fade);
        }
        Vec3 spot = eye.add(forward.scale(Math.max(0.0, this.distance - SPOT_PULLBACK)));
        this.put(SPHERES - 1, spot.x, spot.y, spot.z, this.spotLevel);

        if (this.movedFrom(this.published)) {
            this.published = this.current.clone();
            this.dirty = true;
            this.tinted = false;
        }
    }

    private void put(int index, double x, double y, double z, double level) {
        int i = index * 4;
        this.current[i] = x;
        this.current[i + 1] = y;
        this.current[i + 2] = z;
        this.current[i + 3] = level > 0.05 ? level : 0.0;
    }

    private boolean movedFrom(double[] previous) {
        for (int i = 0; i < this.current.length; i += 4) {
            if (Math.abs(this.current[i + 3] - previous[i + 3]) > LEVEL_THRESHOLD) return true;
            if (this.current[i + 3] <= 0.0) continue;
            if (Math.abs(this.current[i] - previous[i]) > MOVE_THRESHOLD
                    || Math.abs(this.current[i + 1] - previous[i + 1]) > MOVE_THRESHOLD
                    || Math.abs(this.current[i + 2] - previous[i + 2]) > MOVE_THRESHOLD) return true;
        }
        return false;
    }

    private double cast(Vec3 from, Vec3 direction) {
        Vec3 to = from.add(direction.scale(REACH));
        Level level = this.entity.level();
        return BlockGetter.traverseBlocks(from, to, level, (getter, pos) -> {
            BlockState state = getter.getBlockState(pos);
            if (!state.isSolidRender(getter, pos)) return null;
            return new AABB(pos).clip(from, to).map(hit -> hit.distanceTo(from)).orElse(0.0);
        }, getter -> REACH);
    }

    private static double spotIntensity(double distance) {
        return Math.min(15.0, 15.0 - Math.max(0.0, distance - SPOT_NEAR) * SPOT_FALLOFF);
    }

    private static double smooth(double t) {
        t = Mth.clamp(t, 0.0, 1.0);
        return t * t * (3.0 - 2.0 * t);
    }

    public void tint() {
        if (this.tinted) return;
        this.tinted = true;
        double[] spheres = this.published;
        for (int i = 0; i < SPHERES; i++) {
            int j = i * 4;
            if (spheres[j + 3] <= 0.0) {
                HandLanternTint.remove(this.tintKeys[i]);
            } else {
                HandLanternTint.set(this.tintKeys[i], new Vec3(spheres[j], spheres[j + 1], spheres[j + 2]),
                        (float) (spheres[j + 3] + TINT_MARGIN));
            }
        }
    }

    public void untint() {
        for (Object key : this.tintKeys) HandLanternTint.remove(key);
        this.tinted = false;
    }

    @Override
    public double lightAtPos(BlockPos pos, double falloffRatio) {
        double[] spheres = this.published;
        double px = pos.getX() + 0.5;
        double py = pos.getY() + 0.5;
        double pz = pos.getZ() + 0.5;
        double best = 0.0;
        for (int i = 0; i < spheres.length; i += 4) {
            double level = Math.min(15.0, spheres[i + 3]);
            if (level <= best) continue;
            double dx = px - spheres[i];
            double dy = py - spheres[i + 1];
            double dz = pz - spheres[i + 2];
            double light = level - Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (light > best) best = light;
        }
        return best;
    }

    @Override
    public BoundingBox getBoundingBox() {
        double[] spheres = this.published;
        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE, minZ = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;
        for (int i = 0; i < spheres.length; i += 4) {
            double r = Math.min(15.0, spheres[i + 3]);
            if (r <= 0.0) continue;
            minX = Math.min(minX, spheres[i] - r);
            minY = Math.min(minY, spheres[i + 1] - r);
            minZ = Math.min(minZ, spheres[i + 2] - r);
            maxX = Math.max(maxX, spheres[i] + r);
            maxY = Math.max(maxY, spheres[i + 1] + r);
            maxZ = Math.max(maxZ, spheres[i + 2] + r);
        }
        if (minX > maxX) {
            BlockPos pos = this.entity.blockPosition();
            return new BoundingBox(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ());
        }
        return new BoundingBox(Mth.floor(minX), Mth.floor(minY), Mth.floor(minZ),
                Mth.ceil(maxX), Mth.ceil(maxY), Mth.ceil(maxZ));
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
