package com.evandev.spicedcider.compat.bigwater;

import bigwater.BigWater;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.material.Fluid;

public class BigWaterFluidScale {
    public static int of(Fluid fluid) {
        ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid);
        if (id.getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE)) return 1;
        Tuple<Integer, Float> scale = BigWater.textureScales.get("minecraft:" + id.getNamespace() + "/" + id.getPath());
        return scale == null ? 1 : Math.max(1, scale.getA());
    }
}
