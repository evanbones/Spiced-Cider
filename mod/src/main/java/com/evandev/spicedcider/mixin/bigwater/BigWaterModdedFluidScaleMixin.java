package com.evandev.spicedcider.mixin.bigwater;

import bigwater.BigWater;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("bigwater")
@Mixin(value = BigWater.class, remap = false)
public class BigWaterModdedFluidScaleMixin {

    @Inject(method = "getTextureScale", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$moddedFluidScale(String fluid, CallbackInfoReturnable<Tuple<Integer, Float>> cir) {
        if (BigWater.textureScales.containsKey(fluid)) return;
        ResourceLocation id = ResourceLocation.tryParse(fluid);
        if (id == null || id.getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE)) return;
        String path = id.getPath();
        String key = path.startsWith("flowing_")
                ? "minecraft:flowing_" + id.getNamespace() + "/" + path.substring("flowing_".length())
                : "minecraft:" + id.getNamespace() + "/" + path;
        Tuple<Integer, Float> scale = BigWater.textureScales.get(key);
        if (scale != null) cir.setReturnValue(scale);
    }
}
