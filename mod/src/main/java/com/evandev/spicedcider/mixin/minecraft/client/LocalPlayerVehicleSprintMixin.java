package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.entities.vehicle.HitchedVehicle;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerVehicleSprintMixin {

    @Shadow
    protected abstract void sendIsSprintingIfNeeded();

    @ModifyReturnValue(method = "vehicleCanSprint", at = @At("RETURN"))
    private boolean spicedcider$driverGallops(boolean original, Entity vehicle) {
        return original || vehicle instanceof HitchedVehicle hitched && hitched.canSprint() && hitched.isDriver((Entity) (Object) this);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void spicedcider$tellServerDriverGallops(CallbackInfo ci) {
        if (((Entity) (Object) this).getVehicle() instanceof HitchedVehicle) sendIsSprintingIfNeeded();
    }
}
