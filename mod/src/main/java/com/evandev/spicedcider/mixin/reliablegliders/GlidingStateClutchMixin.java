package com.evandev.spicedcider.mixin.reliablegliders;

import com.evandev.reliable_gliders.api.GlidingState;
import com.evandev.spicedcider.compat.reliablegliders.GliderClutch;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("reliable_gliders")
@IfModLoaded("modest_meals")
@Mixin(value = GlidingState.class, remap = false, priority = 1500)
public class GlidingStateClutchMixin {

    @WrapMethod(method = "isGliding")
    private static boolean spicedcider$clutchHoldsGliderOpen(Player player, Operation<Boolean> original) {
        return GliderClutch.holdsOpen(player) || original.call(player);
    }

    @Inject(method = "receiveClientState", at = @At("TAIL"))
    private static void spicedcider$clutchReopen(Player player, boolean gliding, CallbackInfo ci) {
        if (gliding) GliderClutch.serverReopen(player);
    }
}
