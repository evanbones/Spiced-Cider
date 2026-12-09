package com.evandev.spicedcider.mixin.polytone;

import com.evandev.spicedcider.compat.polytone.HandLanternCones;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.polytone.api.IShaderInputs;
import net.mehvahdjukaar.polytone.content.shaders.light.PolyShaderPointLights;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("polytone")
@Mixin(value = PolyShaderPointLights.class, remap = false)
public class PolyShaderPointLightsConeMixin {

    @Inject(method = "bindTo", at = @At("HEAD"))
    private void spicedcider$bindLanternCones(IShaderInputs inputs, CallbackInfo ci) {
        HandLanternCones.bind(inputs);
    }
}
