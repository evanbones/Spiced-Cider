package com.evandev.spicedcider.mixin.betterthirdperson;

import com.evandev.spicedcider.entities.horse.HorseMotion;
import com.evandev.spicedcider.entities.vehicle.HitchedVehicle;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("betterthirdperson")
@Mixin(targets = "io.socol.betterthirdperson.api.CustomCamera", remap = false)
public class CustomCameraMixin {

    @Inject(method = "onDisable", at = @At("HEAD"), cancellable = true)
    private void spicedcider$faceForwardWhenMounting(@Coerce Object adapter, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.options.getCameraType().isFirstPerson()) return;
        Entity mount = player.getVehicle();
        if (!HorseMotion.isRealistic(mount) && !(mount instanceof HitchedVehicle)) return;
        player.setYRot(mount.getYRot());
        player.yRotO = player.getYRot();
        player.setYHeadRot(player.getYRot());
        player.yHeadRotO = player.getYRot();
        ci.cancel();
    }
}
