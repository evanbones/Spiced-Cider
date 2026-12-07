package com.evandev.spicedcider.mixin.polytone;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.polytone.content.shaders.light.ColoredLightsManager;
import net.mehvahdjukaar.polytone.content.shaders.light.PointLightStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@IfModLoaded("polytone")
@Mixin(value = ColoredLightsManager.class, remap = false)
public interface ColoredLightsManagerAccessor {

    @Accessor("pointLightStorage")
    PointLightStorage spicedcider$getPointLightStorage();
}
