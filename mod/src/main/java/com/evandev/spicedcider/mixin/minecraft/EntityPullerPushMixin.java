package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.entities.vehicle.HitchedVehicle;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityPullerPushMixin {

    @Inject(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void spicedcider$ridersDoNotPushPuller(Entity other, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (HitchedVehicle.isPulling(self, other) || HitchedVehicle.isPulling(other, self)) ci.cancel();
    }
}
