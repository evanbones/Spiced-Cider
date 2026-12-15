package com.evandev.spicedcider.mixin.controlify;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.isxander.controlify.Controlify;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("controlify")
@Mixin(value = Controlify.class, remap = false)
public abstract class ControlifyControllerSupportMixin {
    @Inject(method = "initializeControlify", at = @At(value = "INVOKE", target = "Ldev/isxander/controlify/driver/sdl/SDLNativesLoader;tryLoad()Z"), cancellable = true)
    private void spicedcider$skipControllers(CallbackInfo ci) {
        if (!SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.controllerSupport, true)) ci.cancel();
    }
}
