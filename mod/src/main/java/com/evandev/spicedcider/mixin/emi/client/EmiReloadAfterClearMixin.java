package com.evandev.spicedcider.mixin.emi.client;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.emi.emi.runtime.EmiReloadManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("emi")
@Mixin(value = EmiReloadManager.class, remap = false)
public class EmiReloadAfterClearMixin {
    @Shadow
    private static volatile boolean clear;

    @Inject(method = "reload", at = @At("HEAD"))
    private static void spicedcider$dropPendingClear(CallbackInfo ci) {
        clear = false;
    }
}
