package com.evandev.spicedcider.mixin.controlify;

import com.evandev.spicedcider.compat.supplementaries.SelectableContainerWheel;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.isxander.controlify.ingame.InGameInputHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("controlify")
@IfModLoaded("supplementaries")
@Mixin(value = InGameInputHandler.class, remap = false)
public class InGameInputItemWheelMixin {

    @Shadow
    private double lookInputX;

    @Shadow
    private double lookInputY;

    @WrapOperation(method = "processPlayerLook", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private void spicedcider$steerItemWheel(LocalPlayer player, double yaw, double pitch, Operation<Void> original) {
        if (!SelectableContainerWheel.onStick(lookInputX, lookInputY)) original.call(player, yaw, pitch);
    }
}
