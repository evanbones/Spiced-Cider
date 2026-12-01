package com.evandev.spicedcider.entities.dungeonsmobs;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

import java.util.EnumSet;

public class ApproachTargetGoal extends MeleeAttackGoal {
    private final double distanceToApproachTo;

    public ApproachTargetGoal(PathfinderMob mob, double distanceToApproachTo, double moveSpeed, boolean followUnseenTarget) {
        super(mob, moveSpeed, followUnseenTarget);
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        this.distanceToApproachTo = distanceToApproachTo;
    }

    @Override
    public boolean isInterruptable() {
        return true;
    }

    @Override
    public boolean canUse() {
        return super.canUse() && this.farOrHidden();
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse() && this.farOrHidden();
    }

    private boolean farOrHidden() {
        LivingEntity target = this.mob.getTarget();
        return target != null && (this.mob.distanceTo(target) >= this.distanceToApproachTo || !this.mob.hasLineOfSight(target));
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target) {
        this.resetAttackCooldown();
    }
}
