package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.entities.horse.HorseMotion;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(BodyRotationControl.class)
public abstract class BodyRotationControlHorseMixin {
    @Shadow
    @Final
    private Mob mob;

    @Shadow
    protected abstract boolean isMoving();

    @WrapMethod(method = "clientTick")
    private void spicedcider$horsesStandStill(Operation<Void> original) {
        if (isMoving() || !HorseMotion.isRealistic(mob)) {
            original.call();
            return;
        }
        mob.yBodyRot = Mth.approachDegrees(mob.yBodyRot, mob.getYRot(), HorseMotion.IDLE_TURN_SPEED);
        mob.yHeadRot = Mth.rotateIfNecessary(mob.yHeadRot, mob.yBodyRot, mob.getMaxHeadYRot());
    }
}
