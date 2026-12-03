package com.evandev.spicedcider.client.windfx.interact;

import com.evandev.spicedcider.client.windfx.WindFx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class FoliageForces {
    public static final int MAX = 12;
    private static final ArrayDeque<Force> FORCES = new ArrayDeque<>();

    public record Force(double x, double y, double z, float radius, float strength, long created, long lifetime) {
        public double age(long now) {
            return InteractMath.forceAge(now - created, lifetime);
        }

        public double current(long now) {
            return InteractMath.forceLevel(strength, age(now));
        }
    }

    public static void add(double x, double y, double z, float radius, float strength, long lifetime) {
        if (!WindFx.interactivityEnabled()) return;
        long now = InteractClock.now();
        prune(now);
        while (FORCES.size() >= MAX) FORCES.removeFirst();
        FORCES.addLast(new Force(x, y, z, radius, strength, now, lifetime));
    }

    public static void explosion(double x, double y, double z, float power) {
        add(x, y, z, InteractMath.blastRadius(power), InteractMath.blastStrength(power), 900L);
    }

    public static void sweep(double x, double y, double z) {
        add(x, y - 0.4, z, 3.2F, 0.95F, 420L);
    }

    public static void lightning(double x, double y, double z) {
        add(x, y, z, 7.5F, 1.7F, 650L);
    }

    public static void tick(ClientLevel level, Player player) {
        if (!WindFx.interactivityEnabled() || InteractClock.paused()) return;
        for (LightningBolt bolt : level.getEntitiesOfClass(LightningBolt.class, player.getBoundingBox().inflate(12.0), bolt -> bolt.tickCount == 1)) {
            lightning(bolt.getX(), bolt.getY(), bolt.getZ());
        }
    }

    public static List<Force> active(long now) {
        prune(now);
        return new ArrayList<>(FORCES);
    }

    public static Vec2 sample(double x, double y, double z) {
        if (FORCES.isEmpty() || Minecraft.getInstance().level == null) return Vec2.ZERO;
        long now = InteractClock.now();
        prune(now);
        double[] out = new double[2];
        for (Force force : FORCES) {
            InteractMath.addForce(force.x, force.y, force.z, force.radius, force.current(now), x, y, z, out);
        }
        return out[0] == 0.0 && out[1] == 0.0 ? Vec2.ZERO : new Vec2((float) out[0], (float) out[1]);
    }

    public static void clear() {
        FORCES.clear();
    }

    private static void prune(long now) {
        Iterator<Force> iterator = FORCES.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().age(now) >= 1.0) iterator.remove();
        }
    }
}
