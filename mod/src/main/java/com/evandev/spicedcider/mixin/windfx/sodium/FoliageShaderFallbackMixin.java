package com.evandev.spicedcider.mixin.windfx.sodium;

import com.evandev.spicedcider.client.windfx.shader.FoliageShader;
import com.evandev.spicedcider.client.windfx.shader.FoliageShaderSource;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.caffeinemc.mods.sodium.client.gl.shader.GlProgram;
import net.caffeinemc.mods.sodium.client.render.chunk.ShaderChunkRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderInterface;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderOptions;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("sodium")
@Mixin(value = ShaderChunkRenderer.class, remap = false)
public class FoliageShaderFallbackMixin {

    @WrapMethod(method = "createShader")
    private GlProgram<ChunkShaderInterface> spicedcider$unpatchedFallback(String path, ChunkShaderOptions options, Operation<GlProgram<ChunkShaderInterface>> original) {
        try {
            return original.call(path, options);
        } catch (RuntimeException e) {
            if (!FoliageShaderSource.lastPatched()) throw e;
            FoliageShader.disableSodium("the patched terrain shader failed to build: " + e.getMessage());
            return original.call(path, options);
        }
    }
}
