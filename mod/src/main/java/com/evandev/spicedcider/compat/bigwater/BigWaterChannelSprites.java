package com.evandev.spicedcider.compat.bigwater;

import bigwater.BigWater;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;

public final class BigWaterChannelSprites {
    public static int scale(Fluid fluid) {
        return BigWater.getTextureScale(BuiltInRegistries.FLUID.getKey(fluid).toString()).getA();
    }

    public static TextureAtlasSprite sprite(TextureAtlasSprite original) {
        TextureAtlasSprite sprite = BigWater.getTexture(original.contents().name().toString());
        return sprite == null ? original : sprite;
    }
}
