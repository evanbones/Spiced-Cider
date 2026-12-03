package com.evandev.spicedcider.client.windfx.lantern;

import com.evandev.spicedcider.client.windfx.foliage.FoliageVertexData;

public final class LanternMarker {
    public static final int WATER_ALPHA = FoliageVertexData.LANTERN_BASE;

    public static float quantize(float exposure) {
        return FoliageVertexData.round(FoliageVertexData.clamp01(exposure) * 15.0F) / 15.0F;
    }

    public static int alpha(float exposure, boolean water) {
        return water ? WATER_ALPHA : FoliageVertexData.lanternAlpha(quantize(exposure));
    }
}
