package com.evandev.spicedcider.mixin.sodium;

import com.evandev.spicedcider.client.handlantern.HandLanternCone;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.caffeinemc.mods.sodium.client.gl.shader.ShaderLoader;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("sodium")
@IfModLoaded("polytone")
@Mixin(value = ShaderLoader.class, remap = false)
public class HandLanternConeShaderLoaderMixin {

    @WrapMethod(method = "getShaderSource")
    private static String spicedcider$lanternCone(ResourceLocation name, Operation<String> original) {
        String source = original.call(name);
        if (!name.getNamespace().equals("sodium")) return source;
        return switch (name.getPath()) {
            case "blocks/block_layer_opaque.vsh" -> HandLanternCone.patchTerrainVertex(source);
            case "blocks/block_layer_opaque.fsh" -> HandLanternCone.patchTerrainFragment(source);
            default -> source;
        };
    }
}
