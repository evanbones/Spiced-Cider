package com.evandev.spicedcider.mixin.polytone;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.polytone.content.shaders.light.PolyShaderPointLights;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@IfModLoaded("polytone")
@Mixin(value = PolyShaderPointLights.class, remap = false)
public interface PolyShaderPointLightsAccessor {

    @Accessor("positionsUpload")
    float[] spicedcider$getPositions();

    @Accessor("colorsUpload")
    float[] spicedcider$getColors();

    @Accessor("count")
    int spicedcider$getCount();

    @Invoker("repackIfStale")
    void spicedcider$repackIfStale(Vec3 camera);
}
