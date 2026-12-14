package com.evandev.spicedcider.mixin.supplementaries.client;

import com.evandev.spicedcider.compat.supplementaries.SelectableContainerWheel;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("supplementaries")
@Mixin(MouseHandler.class)
public class MouseHandlerItemWheelMixin {

    @WrapOperation(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private void spicedcider$steerItemWheel(LocalPlayer player, double yaw, double pitch, Operation<Void> original) {
        if (!SelectableContainerWheel.onMouseTurn(yaw, pitch)) original.call(player, yaw, pitch);
    }
}
