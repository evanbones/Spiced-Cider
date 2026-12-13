package com.evandev.spicedcider.mixin.quark;

import com.evandev.spicedcider.compat.quark.QuarkRestock;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.violetmoon.quark.content.management.module.AutomaticToolRestockModule;
import org.violetmoon.zeta.event.play.entity.player.ZPlayerDestroyItem;

@IfModLoaded("quark")
@Mixin(value = AutomaticToolRestockModule.class, remap = false)
public class AutomaticRestockOptOutMixin {

    @Inject(method = "onToolBreak", at = @At("HEAD"), cancellable = true)
    private void spicedcider$playerOptedOut(ZPlayerDestroyItem event, CallbackInfo ci) {
        if (QuarkRestock.optedOut(event.getEntity())) ci.cancel();
    }
}
