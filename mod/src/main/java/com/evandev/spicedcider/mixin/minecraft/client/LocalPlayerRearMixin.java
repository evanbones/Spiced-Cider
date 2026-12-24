package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.entities.horse.HorseMotion;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
public class LocalPlayerRearMixin {

    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;jumpableVehicle()Lnet/minecraft/world/entity/PlayerRideableJumping;"))
    private PlayerRideableJumping spicedcider$rearInsteadOfCharging(PlayerRideableJumping mount) {
        if (!(mount instanceof AbstractHorse horse) || !HorseMotion.isRealistic(horse)) return mount;
        return HorseMotion.of(horse).wouldRear(horse, (LocalPlayer) (Object) this) ? null : mount;
    }
}
