package com.evandev.spicedcider.compat.bigwater;

import bigwater.BigWater;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public final class BigWaterChannelSprites {
    public static int scale(TextureAtlasSprite sprite) {
        return BigWater.getTextureScale(sprite.contents().name().toString()).getA();
    }

    public static TextureAtlasSprite sprite(TextureAtlasSprite original) {
        TextureAtlasSprite sprite = BigWater.getTexture(original.contents().name().toString());
        return sprite == null ? original : sprite;
    }
}
