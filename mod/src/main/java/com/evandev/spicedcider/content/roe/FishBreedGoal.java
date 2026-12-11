package com.evandev.spicedcider.content.roe;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class FishBreedGoal extends Goal {
    private static final double SEARCH_RANGE = 8.0;
    private static final int COURTSHIP_TICKS = 100;

    private final PathfinderMob fish;
    private final double speed;
    @Nullable
    private Mob partner;
    private int loveTime;

    public FishBreedGoal(PathfinderMob fish, double speed) {
        this.fish = fish;
        this.speed = speed;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!FishBreedingHelper.inLove(this.fish) || FishBreedingHelper.data(this.fish).pregnant) return false;
        this.partner = this.findPartner();
        return this.partner != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.partner != null && this.partner.isAlive() && FishBreedingHelper.inLove(this.partner)
                && FishBreedingHelper.inLove(this.fish) && this.loveTime < COURTSHIP_TICKS;
    }

    @Override
    public void stop() {
        this.partner = null;
        this.loveTime = 0;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (this.partner == null) return;
        this.fish.getLookControl().setLookAt(this.partner, 10.0F, this.fish.getMaxHeadXRot());
        this.fish.getNavigation().moveTo(this.partner, this.speed);
        this.loveTime++;
        if (this.loveTime >= COURTSHIP_TICKS - 1 && this.fish.distanceToSqr(this.partner) < 9.0) {
            FishBreedingHelper.breed(this.fish, this.partner);
        }
    }

    @Nullable
    private Mob findPartner() {
        Mob best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Mob other : this.fish.level().getEntitiesOfClass(Mob.class, this.fish.getBoundingBox().inflate(SEARCH_RANGE),
                other -> other != this.fish && other.getType() == this.fish.getType() && other.isAlive())) {
            if (!FishBreedingHelper.inLove(other) || FishBreedingHelper.data(other).pregnant) continue;
            double distance = this.fish.distanceToSqr(other);
            if (distance < bestDistance) {
                best = other;
                bestDistance = distance;
            }
        }
        return best;
    }
}
