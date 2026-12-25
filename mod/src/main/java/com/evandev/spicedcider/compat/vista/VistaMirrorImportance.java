package com.evandev.spicedcider.compat.vista;

import net.mehvahdjukaar.moonlight.api.util.math.Vec2i;
import net.mehvahdjukaar.vista.common.mirror.MirrorBlockEntity;
import net.minecraft.world.phys.Vec3;

public final class VistaMirrorImportance {
    private static final double IMPORTANCE_FACTOR = 150.0;
    private static final double FULL_RESOLUTION_DIST_SQ = 24.0 * 24.0;
    private static final double HALF_RESOLUTION_DIST_SQ = 40.0 * 40.0;

    public static double scale(MirrorBlockEntity mirror, Vec3 eye, int recursionDepth) {
        Vec2i connected = mirror.getConnectedCount();
        double area = Math.max(1, connected.x()) * (double) Math.max(1, connected.y());
        double distSq = Math.max(1.0, eye.distanceToSqr(Vec3.atCenterOf(mirror.getBlockPos())));
        double scale = IMPORTANCE_FACTOR * area / distSq;

        if (distSq > HALF_RESOLUTION_DIST_SQ) {
            scale *= 16.0;
        } else if (distSq > FULL_RESOLUTION_DIST_SQ) {
            scale *= 4.0;
        }
        if (recursionDepth > 0) {
            scale /= 1 << Math.min(recursionDepth, 3);
        }
        return Math.min(1.0, scale);
    }
}
