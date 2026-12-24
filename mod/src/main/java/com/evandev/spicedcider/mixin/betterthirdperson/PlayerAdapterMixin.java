package com.evandev.spicedcider.mixin.betterthirdperson;

import com.evandev.spicedcider.entities.horse.HorseMotion;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("betterthirdperson")
@Mixin(targets = "io.socol.betterthirdperson.impl.PlayerAdapter", remap = false)
public class PlayerAdapterMixin {
    @Shadow
    @Final
    private Player player;

    @ModifyReturnValue(method = "hasAllowedVehicle", at = @At("RETURN"))
    private boolean spicedcider$leaveSteeringToRider(boolean allowed) {
        return allowed && !HorseMotion.isRealistic(player.getVehicle());
    }
}
