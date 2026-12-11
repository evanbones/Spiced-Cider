package com.evandev.spicedcider.mixin.neoforge;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import net.neoforged.neoforge.client.ClientHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = ClientHooks.class, remap = false)
public class ClientHooksFluidFogMixin {
    private static final String RENDER_FOG_INIT = "Lnet/neoforged/neoforge/client/event/ViewportEvent$RenderFog;<init>(Lnet/minecraft/client/renderer/FogRenderer$FogMode;Lnet/minecraft/world/level/material/FogType;Lnet/minecraft/client/Camera;FFFLcom/mojang/blaze3d/shaders/FogShape;)V";

    @ModifyArg(method = "onFogRender", at = @At(value = "INVOKE", target = RENDER_FOG_INIT), index = 4)
    private static float spicedcider$fluidFogStart(float near) {
        return RenderSystem.getShaderFogStart();
    }

    @ModifyArg(method = "onFogRender", at = @At(value = "INVOKE", target = RENDER_FOG_INIT), index = 5)
    private static float spicedcider$fluidFogEnd(float far) {
        return RenderSystem.getShaderFogEnd();
    }

    @ModifyArg(method = "onFogRender", at = @At(value = "INVOKE", target = RENDER_FOG_INIT), index = 6)
    private static FogShape spicedcider$fluidFogShape(FogShape shape) {
        return RenderSystem.getShaderFogShape();
    }
}
