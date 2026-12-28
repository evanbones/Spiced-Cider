package com.evandev.spicedcider.compat.bigwater;

import bigwater.BigWater;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;

public class BigWaterFluidScale {
    public static int of(TextureAtlasSprite sprite) {
        ResourceLocation id = sprite.contents().name();
        if (id.getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE)) return 1;
        Tuple<Integer, Float> scale = BigWater.textureScales.get(id.getPath());
        return scale == null ? 1 : Math.max(1, scale.getA());
    }
}
