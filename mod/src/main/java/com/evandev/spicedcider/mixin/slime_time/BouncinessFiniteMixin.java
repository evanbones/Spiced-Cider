package com.evandev.spicedcider.mixin.slime_time;

import cc.cassian.slime.api.Bounciness;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@IfModLoaded("slime_time")
@Mixin(value = Bounciness.class, remap = false)
public class BouncinessFiniteMixin {

    @ModifyVariable(method = "getMovementAfterCollisions", at = @At("STORE"), name = "portionWithMovement")
    private static double spicedcider$clampPortion(double portion) {
        return Double.isNaN(portion) ? 0.0 : Math.max(0.0, Math.min(portion, 1.0));
    }

    @ModifyReturnValue(method = "getMovementAfterCollisions", at = @At("RETURN"))
    private static Vec3 spicedcider$finiteMovement(Vec3 movement) {
        if (Double.isFinite(movement.x) && Double.isFinite(movement.y) && Double.isFinite(movement.z)) {
            return movement;
        }
        return new Vec3(Double.isFinite(movement.x) ? movement.x : 0.0, Double.isFinite(movement.y) ? movement.y : 0.0, Double.isFinite(movement.z) ? movement.z : 0.0);
    }
}
