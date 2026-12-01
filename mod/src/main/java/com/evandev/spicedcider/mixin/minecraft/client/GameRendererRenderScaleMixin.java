package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.client.render.RenderScale;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererRenderScaleMixin {
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;renderLevel(Lnet/minecraft/client/DeltaTracker;)V"))
    private void spicedcider$beginRenderScale(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
        RenderScale.begin();
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;doEntityOutline()V", shift = At.Shift.AFTER))
    private void spicedcider$endRenderScale(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
        RenderScale.end();
    }
}
