package com.evandev.spicedcider.mixin.roxy;

import com.evandev.spicedcider.compat.voxy.RoxyFogOverride;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("roxy")
@Mixin(targets = "me.cortex.voxy.client.core.NormalRenderPipeline", remap = false)
public class RoxyTerrainFogMixin {

    @Inject(method = "setup", require = 0, at = @At(value = "INVOKE", target = "Lnet/rasanovum/roxy/fog/RoxyVoxyFogPatch;prepareTerrainFog(Ljava/lang/Object;)V", shift = At.Shift.AFTER))
    private void spicedcider$fillTerrainFog(CallbackInfoReturnable<Integer> cir) {
        RoxyFogOverride.fillTerrainFog();
    }
}
