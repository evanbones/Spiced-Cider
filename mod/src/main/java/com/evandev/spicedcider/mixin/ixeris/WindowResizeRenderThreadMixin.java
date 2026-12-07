package com.evandev.spicedcider.mixin.ixeris;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("ixeris")
@Mixin(Window.class)
public class WindowResizeRenderThreadMixin {

    @WrapMethod(method = "onFramebufferResize")
    private void spicedcider$framebufferOnRenderThread(long window, int width, int height, Operation<Void> original) {
        if (RenderSystem.isOnRenderThread()) original.call(window, width, height);
        else Minecraft.getInstance().execute(() -> original.call(window, width, height));
    }

    @WrapMethod(method = "onResize")
    private void spicedcider$resizeOnRenderThread(long window, int width, int height, Operation<Void> original) {
        if (RenderSystem.isOnRenderThread()) original.call(window, width, height);
        else Minecraft.getInstance().execute(() -> original.call(window, width, height));
    }
}
