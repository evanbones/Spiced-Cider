package com.evandev.spicedcider.mixin.windfx;

import com.evandev.spicedcider.client.windfx.shader.VanillaFoliageShader;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GameRenderer.class)
public class GameRendererFoliageShaderMixin {

    @ModifyReturnValue(method = "getRendertypeCutoutMippedShader", at = @At("RETURN"))
    private static ShaderInstance spicedcider$windFoliageMippedShader(ShaderInstance original) {
        return VanillaFoliageShader.replace(original, true);
    }

    @ModifyReturnValue(method = "getRendertypeCutoutShader", at = @At("RETURN"))
    private static ShaderInstance spicedcider$windFoliageShader(ShaderInstance original) {
        return VanillaFoliageShader.replace(original, false);
    }
}
