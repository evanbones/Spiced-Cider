package com.evandev.spicedcider.mixin.mapatlases;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("map_atlases")
@Mixin(targets = "pepjebs.mapatlases.client.screen.DecorationBookmarkButton", remap = false)
public abstract class DecorationBookmarkModifiersMixin {
    @Shadow
    protected abstract void updateModifierKeys();

    @Inject(method = "onClick(DD)V", at = @At("HEAD"))
    private void spicedcider$readModifiers(double mouseX, double mouseY, CallbackInfo ci) {
        updateModifierKeys();
    }
}
