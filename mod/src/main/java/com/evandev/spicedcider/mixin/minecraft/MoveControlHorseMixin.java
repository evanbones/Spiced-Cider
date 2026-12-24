package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.entities.horse.HorseMotion;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MoveControl.class)
public class MoveControlHorseMixin {
    @Shadow
    @Final
    protected Mob mob;

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/control/MoveControl;rotlerp(FFF)F"))
    private float spicedcider$horsesTurnGradually(MoveControl control, float from, float to, float limit, Operation<Float> original) {
        return original.call(control, from, to, HorseMotion.isRealistic(mob) ? Math.min(limit, HorseMotion.WALK_TURN_SPEED) : limit);
    }
}
