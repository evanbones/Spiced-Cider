package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.entities.horse.HorseMotion;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WaterAvoidingRandomStrollGoal.class)
public abstract class StrollGoalHorseMixin extends RandomStrollGoal {

    public StrollGoalHorseMixin(PathfinderMob mob, double speedModifier) {
        super(mob, speedModifier);
    }

    @ModifyReturnValue(method = "getPosition", at = @At("RETURN"))
    @Nullable
    private Vec3 spicedcider$horsesSkipTinyStrolls(@Nullable Vec3 target) {
        if (target == null || !HorseMotion.isRealistic(mob)) return target;
        return target.closerThan(mob.position(), HorseMotion.SHORTEST_STROLL) ? null : target;
    }
}
