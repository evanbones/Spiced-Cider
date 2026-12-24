package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.entities.horse.HorseMotion;
import com.evandev.spicedcider.entities.vehicle.HitchedVehicle;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = LocalPlayer.class, priority = 1500)
public class LocalPlayerCarriedViewMixin {

    @ModifyReturnValue(method = "getViewYRot", at = @At("RETURN"))
    private float spicedcider$smoothCarriedView(float original, float partialTick) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        Entity mount = player.getVehicle();
        if (!(mount instanceof HitchedVehicle) && !HorseMotion.isRealistic(mount)) return original;
        return HorseMotion.localView(player, partialTick);
    }
}
