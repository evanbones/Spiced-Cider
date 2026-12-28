package com.evandev.spicedcider.mixin.bigwater;

import bigwater.BigWater;
import bigwater.Config;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.util.Tuple;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("bigwater")
@Mixin(value = BigWater.class, remap = false)
public class BigWaterSharedLookupMixin {

    @Inject(method = "getTextureScale", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$scaleDespiteFailedTexture(String texture, CallbackInfoReturnable<Tuple<Integer, Float>> cir) {
        if (Config.FORCE_FALLBACK_SCALE.get()) return;
        Tuple<Integer, Float> scale = BigWater.textureScales.get(texture.substring(texture.indexOf(':') + 1));
        if (scale != null) cir.setReturnValue(scale);
    }
}
