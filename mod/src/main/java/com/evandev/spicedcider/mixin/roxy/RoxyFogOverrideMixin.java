package com.evandev.spicedcider.mixin.roxy;

import com.evandev.spicedcider.compat.voxy.RoxyFogOverride;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.renderer.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("roxy")
@Mixin(value = FogRenderer.class, priority = 2500)
public class RoxyFogOverrideMixin {

    @Inject(method = "setupFog", at = @At("HEAD"))
    private static void spicedcider$clearTerrainFogOverride(CallbackInfo ci) {
        RoxyFogOverride.clear();
    }

    @Inject(method = "setupFog", at = @At("RETURN"))
    private static void spicedcider$applyTerrainFogOverride(CallbackInfo ci) {
        RoxyFogOverride.apply();
    }
}
