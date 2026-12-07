package com.evandev.spicedcider.client.windfx.interact;

import com.evandev.spicedcider.client.windfx.WindFx;
import com.evandev.spicedcider.client.windfx.foliage.FoliageProfile;
import com.evandev.spicedcider.client.windfx.foliage.FoliageProfiles;
import com.evandev.spicedcider.client.windfx.foliage.FoliageShapes;
import com.evandev.spicedcider.client.windfx.shader.FoliageShader;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public final class FoliageImpulses {
    public static final int MAX_BLOCKS = 192;
    private static final double CHANGE_SQ = 2.5e-5;
    private static final Long2ObjectOpenHashMap<Active> ACTIVE = new Long2ObjectOpenHashMap<>();
    private static final List<Entity> SELECTED = new ArrayList<>();
    private static volatile Long2ObjectMap<Impulse> snapshot = Long2ObjectMaps.emptyMap();

    public record Impulse(float x, float z) {
    }

    private static final class Active {
        private final double[] value = new double[2];
        private long updated;
    }

    public static boolean active() {
        return !FoliageShader.markersActive() && WindFx.interactivityEnabled();
    }

    @Nullable
    public static Impulse at(BlockPos pos) {
        return snapshot.get(pos.asLong());
    }

    @Nullable
    public static Impulse at(long packedPos) {
        return snapshot.get(packedPos);
    }

    public static void release() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null) {
            for (long key : ACTIVE.keySet()) markDirty(minecraft, key);
        }
        clear();
    }

    public static void clear() {
        ACTIVE.clear();
        SELECTED.clear();
        snapshot = Long2ObjectMaps.emptyMap();
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        Player player = minecraft.player;
        if (level == null || player == null || !active()) {
            if (!ACTIVE.isEmpty() || !snapshot.isEmpty()) release();
            return;
        }
        if (InteractClock.paused()) return;
        long now = InteractClock.now();
        Long2ObjectOpenHashMap<double[]> touched = new Long2ObjectOpenHashMap<>();
        Interactors.select(level, player, SELECTED);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        double[] impulse = new double[2];
        for (Entity entity : SELECTED) {
            double[] shape = Interactors.shapeOf(entity);
            double r = shape[InteractMath.RADIUS];
            double x0 = Math.min(shape[InteractMath.X], shape[InteractMath.X] + shape[InteractMath.TRAIL_X]) - r;
            double x1 = Math.max(shape[InteractMath.X], shape[InteractMath.X] + shape[InteractMath.TRAIL_X]) + r;
            double z0 = Math.min(shape[InteractMath.Z], shape[InteractMath.Z] + shape[InteractMath.TRAIL_Z]) - r;
            double z1 = Math.max(shape[InteractMath.Z], shape[InteractMath.Z] + shape[InteractMath.TRAIL_Z]) + r;
            int y0 = Mth.floor(shape[InteractMath.MIN_Y] - 0.55);
            int y1 = Mth.floor(shape[InteractMath.MAX_Y] + 0.55);
            for (int bx = Mth.floor(x0); bx <= Mth.floor(x1); bx++) {
                for (int bz = Mth.floor(z0); bz <= Mth.floor(z1); bz++) {
                    for (int by = y0; by <= y1; by++) {
                        pos.set(bx, by, bz);
                        if (!interactive(level, pos)) continue;
                        InteractMath.nudge(bx + 0.5, bz + 0.5, shape, impulse);
                        if (impulse[0] == 0.0 && impulse[1] == 0.0) continue;
                        accumulate(touched, pos.asLong(), impulse[0], impulse[1]);
                    }
                }
            }
        }
        double[] sample = new double[2];
        for (FoliageForces.Force force : FoliageForces.active(now)) {
            double current = force.current(now);
            double radius = force.radius();
            double vertical = Math.min(radius, 3.0);
            int x0 = Mth.floor(force.x() - radius);
            int x1 = Mth.floor(force.x() + radius);
            int y0 = Mth.floor(force.y() - vertical);
            int y1 = Mth.floor(force.y() + vertical);
            int z0 = Mth.floor(force.z() - radius);
            int z1 = Mth.floor(force.z() + radius);
            for (int bx = x0; bx <= x1; bx++) {
                for (int bz = z0; bz <= z1; bz++) {
                    for (int by = y0; by <= y1; by++) {
                        pos.set(bx, by, bz);
                        if (!interactive(level, pos)) continue;
                        sample[0] = 0.0;
                        sample[1] = 0.0;
                        InteractMath.addForce(force.x(), force.y(), force.z(), force.radius(), current, bx + 0.5, by + 0.5, bz + 0.5, sample);
                        double ix = sample[0] * InteractMath.PUSH_SCALE;
                        double iz = sample[1] * InteractMath.PUSH_SCALE;
                        if (!InteractMath.visible(ix, iz)) continue;
                        accumulate(touched, pos.asLong(), ix, iz);
                    }
                }
            }
        }
        double px = player.getX();
        double py = player.getY();
        double pz = player.getZ();
        Comparator<Long2ObjectMap.Entry<double[]>> order = Comparator.comparingDouble(entry -> priority(entry.getLongKey(), entry.getValue(), px, py, pz));
        List<Long2ObjectMap.Entry<double[]>> kept = new ArrayList<>(touched.long2ObjectEntrySet());
        if (kept.size() > MAX_BLOCKS) {
            kept.sort(order);
            kept = kept.subList(0, MAX_BLOCKS);
        }
        Long2ObjectOpenHashMap<double[]> targets = new Long2ObjectOpenHashMap<>();
        for (Long2ObjectMap.Entry<double[]> entry : kept) targets.put(entry.getLongKey(), entry.getValue());
        update(minecraft, targets, now, px, py, pz);
    }

    private static void update(Minecraft minecraft, Long2ObjectOpenHashMap<double[]> targets, long now, double px, double py, double pz) {
        for (Long2ObjectMap.Entry<double[]> entry : targets.long2ObjectEntrySet()) {
            long key = entry.getLongKey();
            Active current = ACTIVE.get(key);
            if (current == null) {
                current = new Active();
                current.value[0] = entry.getValue()[0];
                current.value[1] = entry.getValue()[1];
                ACTIVE.put(key, current);
                markDirty(minecraft, key);
            } else {
                double ox = current.value[0];
                double oz = current.value[1];
                InteractMath.follow(current.value, entry.getValue());
                if (changed(ox, oz, current.value)) markDirty(minecraft, key);
            }
            current.updated = now;
        }
        var iterator = ACTIVE.long2ObjectEntrySet().iterator();
        while (iterator.hasNext()) {
            Long2ObjectMap.Entry<Active> entry = iterator.next();
            long key = entry.getLongKey();
            if (targets.containsKey(key)) continue;
            Active current = entry.getValue();
            double ox = current.value[0];
            double oz = current.value[1];
            InteractMath.settle(current.value, now - current.updated);
            current.updated = now;
            if (!InteractMath.visible(current.value[0], current.value[1])) {
                iterator.remove();
                markDirty(minecraft, key);
            } else if (changed(ox, oz, current.value)) {
                markDirty(minecraft, key);
            }
        }
        if (ACTIVE.size() > MAX_BLOCKS) {
            long[] keys = ACTIVE.keySet().toLongArray();
            Long[] sorted = new Long[keys.length];
            for (int i = 0; i < keys.length; i++) sorted[i] = keys[i];
            Arrays.sort(sorted, Comparator.comparingDouble(key -> priority(key, ACTIVE.get((long) key).value, px, py, pz)));
            for (int i = MAX_BLOCKS; i < sorted.length; i++) {
                long key = sorted[i];
                ACTIVE.remove(key);
                markDirty(minecraft, key);
            }
        }
        Long2ObjectOpenHashMap<Impulse> next = new Long2ObjectOpenHashMap<>();
        for (Long2ObjectMap.Entry<Active> entry : ACTIVE.long2ObjectEntrySet()) {
            double[] v = entry.getValue().value;
            if (InteractMath.visible(v[0], v[1])) next.put(entry.getLongKey(), new Impulse((float) v[0], (float) v[1]));
        }
        snapshot = next;
    }

    private static boolean interactive(ClientLevel level, BlockPos pos) {
        FoliageProfile profile = FoliageProfiles.get(FoliageShapes.effectiveState(level, pos));
        return profile != null && profile.interactive();
    }

    private static void accumulate(Long2ObjectOpenHashMap<double[]> touched, long key, double x, double z) {
        double[] value = touched.get(key);
        if (value == null) {
            touched.put(key, InteractMath.capNudge(new double[]{x, z}));
        } else {
            value[0] += x;
            value[1] += z;
            InteractMath.capNudge(value);
        }
    }

    private static boolean changed(double ox, double oz, double[] value) {
        double dx = value[0] - ox;
        double dz = value[1] - oz;
        return dx * dx + dz * dz > CHANGE_SQ;
    }

    private static double priority(long key, double[] value, double px, double py, double pz) {
        double dx = BlockPos.getX(key) + 0.5 - px;
        double dy = BlockPos.getY(key) + 0.5 - py;
        double dz = BlockPos.getZ(key) + 0.5 - pz;
        return dx * dx + dy * dy + dz * dz - 24.0 * (value[0] * value[0] + value[1] * value[1]);
    }

    private static void markDirty(Minecraft minecraft, long key) {
        int x = BlockPos.getX(key);
        int y = BlockPos.getY(key);
        int z = BlockPos.getZ(key);
        minecraft.levelRenderer.setBlocksDirty(x, y, z, x, y, z);
    }
}
