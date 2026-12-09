package com.evandev.spicedcider.mixin.notenoughanimations;

import com.evandev.spicedcider.client.hands.WorkingHands;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("notenoughanimations")
@Mixin(targets = "dev.tr7zw.notenoughanimations.animations.hands.EatDrinkAnimation", remap = false)
public class EatDrinkAnimationPolishMixin {

    @Inject(method = "isValid", at = @At("HEAD"), cancellable = true)
    private void spicedcider$skipPolishing(AbstractClientPlayer player, @Coerce Object data, CallbackInfoReturnable<Boolean> cir) {
        if (WorkingHands.polishing(player)) cir.setReturnValue(false);
    }
}
