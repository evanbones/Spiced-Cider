package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.entities.vehicle.HitchedVehicle;
import com.evandev.spicedcider.entities.vehicle.VehicleHitch;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public class MobHitchedSteeringMixin {

    @Inject(method = "serverAiStep", at = @At("TAIL"))
    private void spicedcider$steerFromVehicle(CallbackInfo ci) {
        if (!((Object) this instanceof AbstractHorse horse)) return;
        HitchedVehicle vehicle = VehicleHitch.vehicleOf(horse);
        if (vehicle != null) vehicle.steer(horse);
    }
}
