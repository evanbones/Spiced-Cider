package com.evandev.spicedcider.client.windfx.foliage;

public final class FoliageVertexData {
    public static final int UNMARKED = -1;
    public static final int PLANT_BASE = 17;
    public static final int PLANT_MAX = 44;
    public static final int LEAF_BASE = 45;
    public static final int LEAF_MAX = 72;
    public static final int LANTERN_BASE = 73;
    public static final int LANTERN_MAX = 88;
    public static final int CHAIN_BASE = 89;
    public static final int CHAIN_MAX = 104;
    public static final int COLUMN_BASE = 105;
    public static final int COLUMN_MAX = 132;
    public static final int WIND_LEVELS = 6;
    public static final int INTERACTION_LEVELS = 3;
    public static final float INTERACTION_START = 0.08F;

    public enum Kind {
        NONE, PLANT, COLUMN, LEAF, LANTERN, CHAIN
    }

    public record Decoded(Kind kind, int windLevel, int interactionLevel, float wind, float interaction) {
        public boolean plant() {
            return kind == Kind.PLANT || kind == Kind.COLUMN;
        }

        public boolean marked() {
            return kind != Kind.NONE;
        }
    }

    public static int round(float v) {
        return (int) Math.floor(v + 0.5F);
    }

    public static float clamp01(float v) {
        return v < 0.0F ? 0.0F : Math.min(v, 1.0F);
    }

    public static float quantizeExposure(float exposure) {
        return round(clamp01(exposure) * 7.0F) / 7.0F;
    }

    public static float bend(float columnY, float height, float start) {
        return clamp01((columnY - start) / Math.max(height - start, 0.001F));
    }

    public static float interactionWeight(float columnY, float height) {
        float w = bend(columnY, height, INTERACTION_START);
        if (height > 2.0F && columnY > 2.0F) {
            float top = Math.max(0.34F, Math.min(0.68F, 1.9F / height));
            float t = clamp01((columnY - 2.0F) / Math.max(height - 2.0F, 0.001F));
            w *= 1.0F + (top - 1.0F) * (t * t * (3.0F - 2.0F * t));
        }
        return w;
    }

    public static int windLevel(float windWeight) {
        return Math.max(0, Math.min(WIND_LEVELS, round(clamp01(windWeight) * WIND_LEVELS)));
    }

    public static int interactionLevel(float interactionWeight) {
        return Math.max(0, Math.min(INTERACTION_LEVELS, round(clamp01(interactionWeight) * INTERACTION_LEVELS)));
    }

    public static int plantAlpha(int windLevel, int interactionLevel, boolean coherent) {
        return (coherent ? COLUMN_BASE : PLANT_BASE) + 7 * interactionLevel + windLevel;
    }

    public static int leafAlpha(float weight) {
        return round(LEAF_BASE + 27.0F * clamp01(weight));
    }

    public static float leafWeight(float x, float y, float z) {
        float cx = clamp01(x);
        float cy = clamp01(y);
        float cz = clamp01(z);
        float edge = 2.0F * Math.max(Math.abs(cx - 0.5F), Math.abs(cz - 0.5F));
        return Math.max(0.10F, Math.min(0.36F, 0.12F + 0.12F * cy + 0.10F * edge));
    }

    public static int lanternAlpha(float exposureQuantized) {
        return round(LANTERN_BASE + 15.0F * (0.12F + (1.0F - 0.12F) * exposureQuantized));
    }

    public static float startHeight(float configuredStart, float profileMultiplier) {
        return clamp01(configuredStart) * profileMultiplier;
    }

    public static int plantVertexAlpha(float modelY, int offset, int height, boolean hanging, float localScale,
                                       float interactionHeightScale, float start, float exposureQuantized,
                                       float swayStrength, float interactionStrength, boolean interactive,
                                       boolean coherent) {
        float distance = hanging ? 1.0F - modelY : modelY;
        float columnY = offset + distance * localScale;
        float interactionY = offset + distance * localScale * interactionHeightScale;
        float wind = bend(columnY, height, start) * exposureQuantized * swayStrength;
        float interaction = clamp01(interactionWeight(interactionY, height) * interactionStrength);
        float marker = interactive ? interaction : 0.0F;
        if (wind <= 0.0F && marker <= 0.0F) return UNMARKED;
        return plantAlpha(windLevel(wind), interactionLevel(marker), coherent);
    }

    public static int leafVertexAlpha(float x, float y, float z, float exposureQuantized, float swayStrength) {
        if (exposureQuantized <= 0.0F) return UNMARKED;
        return leafAlpha(leafWeight(x, y, z) * exposureQuantized * swayStrength);
    }

    public static int leafSnowVertexAlpha(float x, float z, float exposureQuantized, float swayStrength) {
        return leafAlpha(leafWeight(x, 1.0F, z) * exposureQuantized * swayStrength);
    }

    public static Decoded decode(int alpha) {
        return decode((float) alpha);
    }

    public static Decoded decode(float a) {
        if (a >= 16.5F && a <= 44.5F) return decodePlant(a, PLANT_BASE, Kind.PLANT);
        if (a >= 104.5F && a <= 132.5F) return decodePlant(a, COLUMN_BASE, Kind.COLUMN);
        if (a > 44.5F && a <= 72.5F) {
            float w = clamp01((a - LEAF_BASE) / 27.0F);
            return new Decoded(Kind.LEAF, 0, 0, w, 0.0F);
        }
        if (a > 72.5F && a <= 88.5F) {
            float m = clamp01((round(a) - LANTERN_BASE) / 15.0F);
            return new Decoded(Kind.LANTERN, 0, 0, m, 0.0F);
        }
        if (a > 88.5F && a <= 104.5F) {
            float m = clamp01((round(a) - CHAIN_BASE) / 15.0F);
            return new Decoded(Kind.CHAIN, 0, 0, m, 0.0F);
        }
        return new Decoded(Kind.NONE, 0, 0, 0.0F, 0.0F);
    }

    private static Decoded decodePlant(float a, int base, Kind kind) {
        int code = Math.max(0, Math.min(27, round(a) - base));
        int wind = code % 7;
        int interaction = code / 7;
        return new Decoded(kind, wind, interaction, wind / 6.0F, interaction / 3.0F);
    }
}
