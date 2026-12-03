package com.evandev.spicedcider.mixin.windfx.sodium;

import com.evandev.spicedcider.client.windfx.shader.FoliageShader;
import com.evandev.spicedcider.client.windfx.shader.FoliageShaderSource;
import com.evandev.spicedcider.client.windfx.shader.FoliageUniforms;
import com.evandev.spicedcider.client.windfx.shader.sodium.GlUniformFloat4Array;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.caffeinemc.mods.sodium.client.gl.shader.uniform.GlUniformFloat4v;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderOptions;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.DefaultShaderInterface;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ShaderBindingContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("sodium")
@Mixin(value = DefaultShaderInterface.class, remap = false)
public class FoliageShaderInterfaceMixin {

    @Unique
    private GlUniformFloat4v spicedcider$windTime;
    @Unique
    private GlUniformFloat4v spicedcider$wind;
    @Unique
    private GlUniformFloat4v spicedcider$windWeather;
    @Unique
    private GlUniformFloat4v spicedcider$windSway;
    @Unique
    private GlUniformFloat4v spicedcider$windCameraInt;
    @Unique
    private GlUniformFloat4v spicedcider$windCameraFrac;
    @Unique
    private GlUniformFloat4Array spicedcider$windInteractors;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void spicedcider$bindWindFoliage(ShaderBindingContext context, ChunkShaderOptions options, CallbackInfo ci) {
        this.spicedcider$windTime = context.bindUniformOptional(FoliageUniforms.TIME, GlUniformFloat4v::new);
        this.spicedcider$wind = context.bindUniformOptional(FoliageUniforms.WIND, GlUniformFloat4v::new);
        this.spicedcider$windWeather = context.bindUniformOptional(FoliageUniforms.WEATHER, GlUniformFloat4v::new);
        this.spicedcider$windSway = context.bindUniformOptional(FoliageUniforms.SWAY, GlUniformFloat4v::new);
        this.spicedcider$windCameraInt = context.bindUniformOptional(FoliageUniforms.CAMERA_INT, GlUniformFloat4v::new);
        this.spicedcider$windCameraFrac = context.bindUniformOptional(FoliageUniforms.CAMERA_FRAC, GlUniformFloat4v::new);
        this.spicedcider$windInteractors = context.bindUniformOptional(FoliageUniforms.INTERACTORS, GlUniformFloat4Array::new);
        boolean complete = this.spicedcider$windTime != null && this.spicedcider$wind != null && this.spicedcider$windWeather != null
                && this.spicedcider$windSway != null && this.spicedcider$windCameraInt != null && this.spicedcider$windCameraFrac != null
                && this.spicedcider$windInteractors != null;
        if (!complete) {
            if (FoliageShaderSource.lastPatched()) FoliageShader.disableSodium("the patched terrain shader has no wind uniforms");
            this.spicedcider$windTime = null;
        }
    }

    @Inject(method = "setupState", at = @At("TAIL"))
    private void spicedcider$uploadWindFoliage(CallbackInfo ci) {
        if (this.spicedcider$windTime == null) return;
        FoliageUniforms.update();
        this.spicedcider$windTime.set(FoliageUniforms.time);
        this.spicedcider$wind.set(FoliageUniforms.wind);
        this.spicedcider$windWeather.set(FoliageUniforms.weather);
        this.spicedcider$windSway.set(FoliageUniforms.sway);
        this.spicedcider$windCameraInt.set(FoliageUniforms.cameraInt);
        this.spicedcider$windCameraFrac.set(FoliageUniforms.cameraFrac);
        this.spicedcider$windInteractors.set(FoliageUniforms.interactors);
    }
}
