package com.evandev.spicedcider.client.windfx.interact;

import com.evandev.spicedcider.client.windfx.WindFx;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public final class Interactors {
    public static final int MAX = 16;
    public static final int VEC4S = MAX * 2;
    private static final Int2ObjectOpenHashMap<Contact> CONTACTS = new Int2ObjectOpenHashMap<>();
    private static final double[][] UPLOAD = new double[MAX][InteractMath.FIELDS];
    private static final List<Entity> SELECTED = new ArrayList<>();
    private static int count;
    private static long lastGameTime = Long.MIN_VALUE;
    private static boolean frameClaimed;

    private static final class Contact {
        private final double[] previous = new double[InteractMath.FIELDS];
        private final double[] target = new double[InteractMath.FIELDS];
        private long updated;
        private long touched;

        private double[] sample(long now, double[] out) {
            return InteractMath.blend(previous, target, InteractMath.contactBlend(now - updated), out);
        }
    }

    private record Candidate(double[] data, double priority) {
    }

    public static void onFrameStart() {
        frameClaimed = false;
    }

    public static void requestUpdate() {
        if (frameClaimed) return;
        frameClaimed = true;
        update();
    }

    public static void clear() {
        CONTACTS.clear();
        SELECTED.clear();
        count = 0;
        lastGameTime = Long.MIN_VALUE;
    }

    private static void update() {
        InteractClock.poll();
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        Player player = minecraft.player;
        if (!WindFx.interactivityEnabled() || level == null || player == null) {
            clear();
            return;
        }
        if (InteractClock.paused()) return;
        long now = InteractClock.now();
        long gameTime = level.getGameTime();
        if (gameTime != lastGameTime) {
            lastGameTime = gameTime;
            select(level, player, SELECTED);
            refresh(now);
        }
        rebuild(now, player);
    }

    public static void select(ClientLevel level, Player player, List<Entity> out) {
        out.clear();
        AABB box = player.getBoundingBox().inflate(12.0);
        for (Entity entity : level.getEntities((Entity) null, box, Interactors::qualifies)) {
            if (entity != player) out.add(entity);
        }
        if (out.size() >= MAX) {
            out.sort(Comparator.comparingDouble(entity -> entity.distanceToSqr(player)));
            out.subList(MAX - 1, out.size()).clear();
        }
        out.add(0, player);
    }

    private static boolean qualifies(Entity entity) {
        if (entity.isSpectator() || entity.isRemoved()) return false;
        AABB box = entity.getBoundingBox();
        if (box.getXsize() < 0.1 || box.getZsize() < 0.1) return false;
        if (entity instanceof LivingEntity) return true;
        Vec3 motion = entity.getDeltaMovement();
        double speed = motion.x * motion.x + motion.z * motion.z;
        if (entity instanceof AbstractMinecart) return speed >= 0.0036;
        if (entity instanceof Projectile) return speed >= 0.01;
        return speed >= 0.0004;
    }

    public static double[] shapeOf(Entity entity) {
        AABB box = entity.getBoundingBox();
        double width = Math.max(box.getXsize(), box.getZsize());
        boolean flying = entity instanceof Player player && player.isFallFlying();
        Vec3 motion = entity.getDeltaMovement();
        InteractMath.Body body = entity instanceof Projectile ? InteractMath.Body.PROJECTILE
                : entity instanceof AbstractMinecart ? InteractMath.Body.MINECART
                : entity instanceof AbstractHorse ? InteractMath.Body.HORSE
                : flying ? InteractMath.Body.GLIDER : InteractMath.Body.PLAIN;
        return InteractMath.footprint(entity.getX(), box.minY, box.maxY, entity.getZ(), width, box.getYsize(),
                motion.x, motion.z, body, WindFx.config().foliagePushScale());
    }

    private static void refresh(long now) {
        double[] scratch = new double[InteractMath.FIELDS];
        for (Entity entity : SELECTED) {
            double[] shape = shapeOf(entity);
            Contact contact = CONTACTS.get(entity.getId());
            if (contact == null) {
                contact = new Contact();
                System.arraycopy(shape, 0, contact.previous, 0, InteractMath.FIELDS);
                CONTACTS.put(entity.getId(), contact);
            } else {
                contact.sample(now, scratch);
                System.arraycopy(scratch, 0, contact.previous, 0, InteractMath.FIELDS);
            }
            System.arraycopy(shape, 0, contact.target, 0, InteractMath.FIELDS);
            contact.updated = now;
            contact.touched = now;
        }
        Iterator<Int2ObjectMap.Entry<Contact>> iterator = CONTACTS.int2ObjectEntrySet().iterator();
        while (iterator.hasNext()) {
            if (now - iterator.next().getValue().touched > InteractMath.CONTACT_LIFE_MS) iterator.remove();
        }
    }

    private static void rebuild(long now, Player player) {
        List<Candidate> candidates = new ArrayList<>();
        double px = player.getX();
        double py = player.getY();
        double pz = player.getZ();
        for (Contact contact : CONTACTS.values()) {
            double decay = InteractMath.contactFade(now - contact.touched);
            if (decay <= InteractMath.MIN_UPLOAD_STRENGTH) continue;
            double[] data = contact.sample(now, new double[InteractMath.FIELDS]);
            data[InteractMath.STRENGTH] *= decay;
            candidates.add(new Candidate(data, priority(data, px, py, pz)));
        }
        for (FoliageForces.Force force : FoliageForces.active(now)) {
            double strength = force.current(now);
            if (strength <= InteractMath.MIN_UPLOAD_STRENGTH) continue;
            double[] data = new double[InteractMath.FIELDS];
            data[InteractMath.X] = force.x();
            data[InteractMath.MIN_Y] = force.y() - 0.45 * force.radius();
            data[InteractMath.MAX_Y] = force.y() + 0.45 * force.radius();
            data[InteractMath.Z] = force.z();
            data[InteractMath.RADIUS] = force.radius();
            data[InteractMath.STRENGTH] = strength;
            candidates.add(new Candidate(data, priority(data, px, py, pz)));
        }
        candidates.sort(Comparator.comparingDouble(Candidate::priority));
        count = Math.min(MAX, candidates.size());
        for (int i = 0; i < count; i++) {
            System.arraycopy(candidates.get(i).data, 0, UPLOAD[i], 0, InteractMath.FIELDS);
        }
    }

    private static double priority(double[] data, double px, double py, double pz) {
        double dx = data[InteractMath.X] - px;
        double dy = data[InteractMath.MIN_Y] - py;
        double dz = data[InteractMath.Z] - pz;
        return dx * dx + dy * dy + dz * dz - 18.0 * data[InteractMath.STRENGTH];
    }

    public static int write(float[] out, double cameraX, double cameraY, double cameraZ) {
        Arrays.fill(out, 0.0F);
        for (int i = 0; i < count; i++) {
            double[] data = UPLOAD[i];
            int o = i * 8;
            out[o] = (float) (data[InteractMath.X] - cameraX);
            out[o + 1] = (float) (data[InteractMath.MIN_Y] - cameraY);
            out[o + 2] = (float) (data[InteractMath.Z] - cameraZ);
            out[o + 3] = (float) Math.max(data[InteractMath.RADIUS], 0.001);
            out[o + 4] = (float) (data[InteractMath.MAX_Y] - cameraY);
            out[o + 5] = (float) data[InteractMath.TRAIL_X];
            out[o + 6] = (float) data[InteractMath.TRAIL_Z];
            out[o + 7] = (float) data[InteractMath.STRENGTH];
        }
        return count;
    }
}
