package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.content.entity.skeleton.RangedSkeletons;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RangedBowAttackGoal.class)
public abstract class RangedBowAttackGoalSkeletonMixin {
    @Shadow @Final private Mob mob;
    @Shadow @Final private float attackRadiusSqr;
    @Shadow private int strafingTime;

    @Inject(method = "tick", at = @At("HEAD"))
    private void spicedcider$noStrafing(CallbackInfo ci) {
        if (!RangedSkeletons.applies(this.mob)) return;
        this.strafingTime = Integer.MIN_VALUE;
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/navigation/PathNavigation;moveTo(Lnet/minecraft/world/entity/Entity;D)Z"))
    private boolean spicedcider$holdPositionInRange(PathNavigation navigation, Entity target, double speed, Operation<Boolean> original) {
        if (RangedSkeletons.applies(this.mob) && this.mob.distanceToSqr(target) <= this.attackRadiusSqr
                && this.mob.getSensing().hasLineOfSight(target)) {
            navigation.stop();
            return false;
        }
        return original.call(navigation, target, speed);
    }
}
