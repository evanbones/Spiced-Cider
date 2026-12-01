package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.client.render.RenderScale;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Window.class)
public class WindowRenderScaleMixin {
    @ModifyReturnValue(method = "getWidth", at = @At("RETURN"))
    private int spicedcider$scaledWidth(int width) {
        return RenderScale.width(width);
    }

    @ModifyReturnValue(method = "getHeight", at = @At("RETURN"))
    private int spicedcider$scaledHeight(int height) {
        return RenderScale.height(height);
    }
}
