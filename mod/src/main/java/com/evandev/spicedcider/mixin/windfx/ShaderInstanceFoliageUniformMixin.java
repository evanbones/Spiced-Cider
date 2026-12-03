package com.evandev.spicedcider.mixin.windfx;

import com.evandev.spicedcider.client.windfx.shader.VanillaFoliageShader;
import net.minecraft.client.renderer.ShaderInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShaderInstance.class)
public class ShaderInstanceFoliageUniformMixin {

    @Inject(method = "apply", at = @At("TAIL"))
    private void spicedcider$windFoliageUniforms(CallbackInfo ci) {
        VanillaFoliageShader.afterApply((ShaderInstance) (Object) this);
    }
}
