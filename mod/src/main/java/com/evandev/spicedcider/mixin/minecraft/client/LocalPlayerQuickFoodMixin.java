package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.content.food.QuickFood;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
public class LocalPlayerQuickFoodMixin {
    @WrapOperation(method = {"aiStep", "canStartSprinting"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"))
    private boolean spicedcider$eatOnTheMove(LocalPlayer player, Operation<Boolean> original) {
        return original.call(player) && !QuickFood.eatingOnTheMove(player);
    }
}
