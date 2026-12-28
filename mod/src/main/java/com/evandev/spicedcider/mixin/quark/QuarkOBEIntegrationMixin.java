package com.evandev.spicedcider.mixin.quark;

import com.evandev.spicedcider.compat.obe.QuarkChestKeys;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("quark")
@IfModLoaded(value = "obe", minVersion = "2.0.0-beta.1")
@Mixin(targets = "org.violetmoon.quark.integration.obe.QuarkOBEIntegration", remap = false)
public class QuarkOBEIntegrationMixin {
    @Inject(method = "init", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$useNewRegistry(CallbackInfo ci) {
        if (ModList.get().isLoaded("lootr")) QuarkChestKeys.registerLootrChests();
        ci.cancel();
    }
}
