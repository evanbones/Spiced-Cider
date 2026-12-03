package com.evandev.spicedcider.mixin.windfx.sodium;

import com.evandev.spicedcider.client.windfx.shader.FoliageShaderSource;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.caffeinemc.mods.sodium.client.gl.shader.ShaderLoader;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("sodium")
@Mixin(value = ShaderLoader.class, remap = false)
public class FoliageShaderLoaderMixin {

    @WrapMethod(method = "getShaderSource")
    private static String spicedcider$windFoliage(ResourceLocation name, Operation<String> original) {
        return FoliageShaderSource.patchSodium(name, original.call(name));
    }
}
