package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.client.render.RenderScale;
import com.mojang.blaze3d.pipeline.RenderTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderTarget.class)
public class RenderTargetRenderScaleMixin {
    @Inject(method = "bindWrite", at = @At("TAIL"))
    private void spicedcider$fullScaledViewport(boolean setViewport, CallbackInfo ci) {
        RenderScale.onBind((RenderTarget) (Object) this);
    }
}
