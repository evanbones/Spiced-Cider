package com.evandev.spicedcider.mixin.create;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.content.processing.basin.BasinRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("create")
@Mixin(BasinRenderer.class)
public class BasinRendererDistanceMixin {
    @ModifyReturnValue(method = "getViewDistance", at = @At("RETURN"))
    private int spicedcider$drawFromFurther(int distance) {
        return Math.max(distance, 64);
    }
}
