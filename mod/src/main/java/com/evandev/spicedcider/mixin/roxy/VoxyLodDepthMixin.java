package com.evandev.spicedcider.mixin.roxy;

import com.evandev.spicedcider.compat.voxy.LodDepth;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import me.cortex.voxy.client.core.AbstractRenderPipeline;
import me.cortex.voxy.client.core.NormalRenderPipeline;
import me.cortex.voxy.client.core.gl.GlTexture;
import me.cortex.voxy.client.core.rendering.Viewport;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("roxy")
@Mixin(value = NormalRenderPipeline.class, remap = false)
public class VoxyLodDepthMixin {

    @Inject(method = "finish", at = @At("HEAD"))
    private void spicedcider$captureLodDepth(Viewport<?> viewport, int framebuffer, int width, int height, CallbackInfo ci) {
        AbstractRenderPipeline pipeline = (AbstractRenderPipeline) (Object) this;
        GlTexture depth = pipeline.fb.getDepthTex();
        if (depth == null) return;
        LodDepth.capture(depth.id, viewport.MVP, pipeline.properties.isZero2One());
    }
}
