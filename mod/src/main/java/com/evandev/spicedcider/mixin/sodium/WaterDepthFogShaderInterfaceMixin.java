package com.evandev.spicedcider.mixin.sodium;

import com.evandev.spicedcider.compat.sodium.WaterDepthFog;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.caffeinemc.mods.sodium.client.gl.shader.uniform.GlUniformFloat4v;
import net.caffeinemc.mods.sodium.client.gl.shader.uniform.GlUniformInt;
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
public class WaterDepthFogShaderInterfaceMixin {

    @Unique
    private boolean spicedcider$translucent;
    @Unique
    private GlUniformFloat4v spicedcider$waterFog;
    @Unique
    private GlUniformInt spicedcider$sceneDepth;
    @Unique
    private GlUniformInt spicedcider$sceneColor;
    @Unique
    private GlUniformFloat4v spicedcider$caustics;
    @Unique
    private GlUniformFloat4v spicedcider$causticLight;
    @Unique
    private GlUniformFloat4v spicedcider$underwater;
    @Unique
    private GlUniformFloat4v spicedcider$waterBox;
    @Unique
    private final GlUniformFloat4v[] spicedcider$waterUv = new GlUniformFloat4v[WaterDepthFog.SPRITE_SLOTS];

    @Inject(method = "<init>", at = @At("TAIL"))
    private void spicedcider$bindWaterFog(ShaderBindingContext context, ChunkShaderOptions options, CallbackInfo ci) {
        this.spicedcider$translucent = options.pass().isTranslucent();
        this.spicedcider$waterFog = context.bindUniformOptional(WaterDepthFog.FOG_UNIFORM, GlUniformFloat4v::new);
        this.spicedcider$sceneDepth = context.bindUniformOptional(WaterDepthFog.DEPTH_UNIFORM, GlUniformInt::new);
        this.spicedcider$sceneColor = context.bindUniformOptional(WaterDepthFog.COLOR_UNIFORM, GlUniformInt::new);
        this.spicedcider$caustics = context.bindUniformOptional(WaterDepthFog.CAUSTICS_UNIFORM, GlUniformFloat4v::new);
        this.spicedcider$causticLight = context.bindUniformOptional(WaterDepthFog.CAUSTIC_LIGHT_UNIFORM, GlUniformFloat4v::new);
        this.spicedcider$underwater = context.bindUniformOptional(WaterDepthFog.UNDERWATER_UNIFORM, GlUniformFloat4v::new);
        this.spicedcider$waterBox = context.bindUniformOptional(WaterDepthFog.WATER_BOX_UNIFORM, GlUniformFloat4v::new);
        for (int i = 0; i < WaterDepthFog.SPRITE_SLOTS; i++) {
            this.spicedcider$waterUv[i] = context.bindUniformOptional(WaterDepthFog.UV_UNIFORM + "[" + i + "]", GlUniformFloat4v::new);
        }
    }

    @Inject(method = "setupState", at = @At("TAIL"))
    private void spicedcider$uploadWaterFog(CallbackInfo ci) {
        if (this.spicedcider$waterFog == null) return;
        boolean bound = this.spicedcider$translucent && WaterDepthFog.bind();
        this.spicedcider$waterFog.set(bound ? WaterDepthFog.fog() : WaterDepthFog.DISABLED);
        if (this.spicedcider$causticLight != null) this.spicedcider$causticLight.set(bound ? WaterDepthFog.causticLight() : WaterDepthFog.DISABLED);
        if (this.spicedcider$underwater != null) this.spicedcider$underwater.set(WaterDepthFog.underwater());
        if (this.spicedcider$waterBox != null) this.spicedcider$waterBox.set(WaterDepthFog.waterBox());
        if (this.spicedcider$caustics != null) this.spicedcider$caustics.set(WaterDepthFog.caustics());
        for (int i = 0; i < WaterDepthFog.SPRITE_SLOTS; i++) {
            if (this.spicedcider$waterUv[i] != null) this.spicedcider$waterUv[i].set(WaterDepthFog.rect(i));
        }
        if (!bound) return;
        if (this.spicedcider$sceneDepth != null) this.spicedcider$sceneDepth.setInt(WaterDepthFog.DEPTH_UNIT);
        if (this.spicedcider$sceneColor != null) this.spicedcider$sceneColor.setInt(WaterDepthFog.COLOR_UNIT);
    }
}
