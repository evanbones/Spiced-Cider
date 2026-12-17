package com.evandev.spicedcider.mixin.atmosphericrain;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.vykket.atmosphericrain.RainOverlayRender;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("atmosphericrain")
@Mixin(value = RainOverlayRender.class, remap = false)
public class RainOverlayRenderMixin {
    @Inject(method = "onRenderGui", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$drawnAsLayer(RenderGuiEvent.Post event, CallbackInfo ci) {
        ci.cancel();
    }
}
