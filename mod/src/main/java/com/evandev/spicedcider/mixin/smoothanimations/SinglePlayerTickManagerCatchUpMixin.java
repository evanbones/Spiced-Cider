package com.evandev.spicedcider.mixin.smoothanimations;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("smooth_animations")
@Mixin(targets = "net.mehvahdjukaar.smooth_animations.common.SinglePlayerTickManager", remap = false)
public class SinglePlayerTickManagerCatchUpMixin {
    @ModifyExpressionValue(method = "allowNextServerTick", at = @At(value = "CONSTANT", args = "intValue=2"))
    private static int spicedcider$queueTicksForCatchUp(int original) {
        return 20;
    }
}
