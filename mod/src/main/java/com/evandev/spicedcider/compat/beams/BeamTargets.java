package com.evandev.spicedcider.compat.beams;

import com.syl.beams.blockentities.BeamBlockEntity;
import com.syl.beams.targeting.BeamTargeting;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public final class BeamTargets {
    private static final double SURFACE_RADIUS = 0.18;
    private static final double HIT_HALF_WIDTH = 0.22;
    private static final double EPSILON = 0.01;

    public static boolean occluded(Level level, Vec3 from, Vec3 to, BeamBlockEntity.BeamLink link) {
        double target = from.distanceTo(to);
        if (target < EPSILON) return false;
        Vec3 dir = to.subtract(from).scale(1.0 / target);
        double entry = target;
        if (link.otherVec != null) {
            double t = cylinderEntry(from, dir, link.selfVec, link.otherVec);
            if (t >= 0 && t < entry) entry = t;
        }
        if (entry <= EPSILON) return false;
        return blocked(level, from, from.add(dir.scale(entry - EPSILON)));
    }

    public static Optional<BeamTargeting.Result> findByHitBox(Vec3 from, Vec3 to, Iterable<BeamBlockEntity> candidates) {
        BeamTargeting.Result best = null;
        double bestDistSq = Double.MAX_VALUE;
        for (BeamBlockEntity be : candidates) {
            Level level = be.getLevel();
            if (be.isRemoved() || level == null) continue;
            for (BeamBlockEntity.BeamLink link : be.getLinks()) {
                Optional<Vec3> hit = hitBox(link).flatMap(box -> box.clip(from, to));
                if (hit.isEmpty()) continue;
                double distSq = from.distanceToSqr(hit.get());
                if (distSq >= bestDistSq || blocked(level, from, hit.get())) continue;
                bestDistSq = distSq;
                best = new BeamTargeting.Result(be.getBlockPos(), be, link, hit.get());
            }
        }
        return Optional.ofNullable(best);
    }

    @Nullable
    public static BeamBlockEntity.BeamLink hitBoxLink(BeamBlockEntity be, Vec3 from, Vec3 to) {
        BeamBlockEntity.BeamLink best = null;
        double bestDistSq = Double.MAX_VALUE;
        for (BeamBlockEntity.BeamLink link : be.getLinks()) {
            Optional<Vec3> hit = hitBox(link).flatMap(box -> box.clip(from, to));
            if (hit.isEmpty()) continue;
            double distSq = from.distanceToSqr(hit.get());
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                best = link;
            }
        }
        return best;
    }

    private static boolean blocked(Level level, Vec3 from, Vec3 to) {
        if (from.distanceToSqr(to) < EPSILON * EPSILON) return false;
        BlockHitResult result = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return result.getType() == HitResult.Type.BLOCK && !BeamSources.isAnchor(level.getBlockState(result.getBlockPos()));
    }

    private static double cylinderEntry(Vec3 origin, Vec3 dir, Vec3 a, Vec3 b) {
        Vec3 axis = b.subtract(a);
        double length = axis.length();
        if (length < 1.0E-6) return -1;
        axis = axis.scale(1.0 / length);
        Vec3 w = origin.subtract(a);
        Vec3 dPerp = dir.subtract(axis.scale(dir.dot(axis)));
        Vec3 wPerp = w.subtract(axis.scale(w.dot(axis)));
        double qa = dPerp.lengthSqr();
        if (qa < 1.0E-10) return -1;
        double qb = 2 * wPerp.dot(dPerp);
        double qc = wPerp.lengthSqr() - SURFACE_RADIUS * SURFACE_RADIUS;
        double disc = qb * qb - 4 * qa * qc;
        if (disc < 0) return -1;
        double t = (-qb - Math.sqrt(disc)) / (2 * qa);
        return Math.max(t, 0);
    }

    private static Optional<AABB> hitBox(BeamBlockEntity.BeamLink link) {
        if (link.otherVec == null) return Optional.empty();
        Vec3 diff = link.otherVec.subtract(link.selfVec);
        double length = diff.length();
        Vec3 centre = length < 1.0E-6 ? link.selfVec : link.selfVec.add(diff.scale(Math.min(0.5, length * 0.5) / length));
        return Optional.of(new AABB(centre, centre).inflate(HIT_HALF_WIDTH));
    }
}
