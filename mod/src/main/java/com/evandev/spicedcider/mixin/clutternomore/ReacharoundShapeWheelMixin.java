package com.evandev.spicedcider.mixin.clutternomore;

import com.evandev.spicedcider.compat.clutternomore.ShapeWheel;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.violetmoon.quark.content.tweaks.module.ReacharoundPlacingModule;
import org.violetmoon.zeta.client.event.play.ZRenderGuiOverlay;

@IfModLoaded("clutternomore")
@IfModLoaded("quark")
@Mixin(value = ReacharoundPlacingModule.Client.class, remap = false)
public class ReacharoundShapeWheelMixin {

    @Inject(method = "onRender", at = @At("HEAD"), cancellable = true)
    private void spicedcider$hideUnderShapeWheel(ZRenderGuiOverlay.Post event, CallbackInfo ci) {
        if (ShapeWheel.isShowing()) ci.cancel();
    }
}
