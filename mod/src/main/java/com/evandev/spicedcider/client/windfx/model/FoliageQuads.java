package com.evandev.spicedcider.client.windfx.model;

import com.evandev.spicedcider.client.windfx.WindFx;
import com.evandev.spicedcider.client.windfx.foliage.FoliageProfile;
import com.evandev.spicedcider.client.windfx.foliage.FoliageShapes;
import com.evandev.spicedcider.client.windfx.foliage.FoliageVertexData;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class FoliageQuads {
    public static final int STRIDE = 8;
    public static final int COLOR = 3;
    private static final int CACHE_LIMIT = 1 << 16;
    private static final int PLANT = 0;
    private static final int LEAF = 1;
    private static final int SNOW = 2;

    private record Params(int kind, int offset, int height, boolean hanging, float localScale,
                          float interactionScale, float start, float exposure, float sway, float interaction,
                          boolean interactive, boolean coherent) {
    }

    private record Key(BakedQuad quad, Params params) {
    }

    private static final Map<Key, BakedQuad> CACHE = new ConcurrentHashMap<>();

    public static void clear() {
        CACHE.clear();
    }

    public static List<BakedQuad> apply(List<BakedQuad> quads, BlockState state, FoliageProfile profile, FoliageData data) {
        if (quads.isEmpty()) return quads;
        if (data.markers()) {
            Params params = markerParams(state, profile, data);
            return params == null ? quads : mark(quads, params);
        }
        float[] impulse = data.impulse();
        FoliageShapes.Segment segment = data.segment();
        if (impulse == null || segment == null || segment.submerged() || profile == null || !profile.plant() || !profile.interactive()) return quads;
        return push(quads, segment, profile, impulse[0], impulse[1]);
    }

    private static Params markerParams(BlockState state, FoliageProfile profile, FoliageData data) {
        if (profile == null) {
            if (!data.leafSnow() || !(state.getBlock() instanceof SnowLayerBlock)) return null;
            float weight = data.snowExposure() * data.snowSway();
            if (weight <= 0.0F) return null;
            return new Params(SNOW, 0, 1, false, 1.0F, 1.0F, 0.0F, weight, 1.0F, 0.0F, false, false);
        }
        if (profile.leaves()) {
            if (data.exposure() <= 0.0F || ItemBlockRenderTypes.getChunkRenderType(Blocks.OAK_LEAVES.defaultBlockState()) == RenderType.solid()) return null;
            return new Params(LEAF, 0, 1, false, 1.0F, 1.0F, 0.0F, data.exposure() * profile.swayStrength(), 1.0F, 0.0F, false, false);
        }
        FoliageShapes.Segment segment = data.segment();
        if (segment == null || segment.submerged()) return null;
        float start = FoliageVertexData.startHeight(WindFx.config().foliageBendStart(), profile.swayStart());
        boolean interactive = profile.interactive() && WindFx.interactivityEnabled();
        return new Params(PLANT, segment.offset(), segment.height(), segment.hanging(), segment.localScale(),
                profile.interactionHeightScale(), start, data.exposure() * profile.swayStrength(), 1.0F,
                profile.interactionStrength(), interactive, profile.coherent());
    }

    private static List<BakedQuad> mark(List<BakedQuad> quads, Params params) {
        List<BakedQuad> out = null;
        for (int i = 0; i < quads.size(); i++) {
            BakedQuad quad = quads.get(i);
            BakedQuad marked = cached(quad, params);
            if (marked != quad && out == null) {
                out = new ArrayList<>(quads.size());
                for (int j = 0; j < i; j++) out.add(quads.get(j));
            }
            if (out != null) out.add(marked);
        }
        return out == null ? quads : out;
    }

    private static BakedQuad cached(BakedQuad quad, Params params) {
        Key key = new Key(quad, params);
        BakedQuad result = CACHE.get(key);
        if (result != null) return result;
        result = markQuad(quad, params);
        if (CACHE.size() >= CACHE_LIMIT) CACHE.clear();
        CACHE.put(key, result);
        return result;
    }

    private static int vertexAlpha(Params params, float x, float y, float z) {
        return switch (params.kind) {
            case PLANT -> FoliageVertexData.plantVertexAlpha(y, params.offset, params.height, params.hanging,
                    params.localScale, params.interactionScale, params.start, params.exposure, params.sway,
                    params.interaction, params.interactive, params.coherent);
            case LEAF -> FoliageVertexData.leafAlpha(FoliageVertexData.leafWeight(x, y, z) * params.exposure);
            default -> FoliageVertexData.leafSnowVertexAlpha(x, z, params.exposure, params.sway);
        };
    }

    private static BakedQuad markQuad(BakedQuad quad, Params params) {
        int[] source = quad.getVertices();
        int[] vertices = null;
        int count = source.length / STRIDE;
        for (int v = 0; v < count; v++) {
            int base = v * STRIDE;
            float x = Float.intBitsToFloat(source[base]);
            float y = Float.intBitsToFloat(source[base + 1]);
            float z = Float.intBitsToFloat(source[base + 2]);
            int alpha = vertexAlpha(params, x, y, z);
            if (alpha == FoliageVertexData.UNMARKED) continue;
            int color = source[base + COLOR];
            int updated = (color & 0x00FFFFFF) | (alpha << 24);
            if (updated == color) continue;
            if (vertices == null) vertices = source.clone();
            vertices[base + COLOR] = updated;
        }
        return vertices == null ? quad : copy(quad, vertices);
    }

    private static List<BakedQuad> push(List<BakedQuad> quads, FoliageShapes.Segment segment, FoliageProfile profile, float ix, float iz) {
        List<BakedQuad> out = new ArrayList<>(quads.size());
        float scale = segment.localScale() * profile.interactionHeightScale();
        for (BakedQuad quad : quads) {
            int[] vertices = quad.getVertices().clone();
            int count = vertices.length / STRIDE;
            for (int v = 0; v < count; v++) {
                int base = v * STRIDE;
                float y = Float.intBitsToFloat(vertices[base + 1]);
                float s = pushWeight(y, segment, scale, profile.interactionStrength());
                if (s <= 0.0F) continue;
                vertices[base] = Float.floatToRawIntBits(Float.intBitsToFloat(vertices[base]) + ix * s);
                vertices[base + 2] = Float.floatToRawIntBits(Float.intBitsToFloat(vertices[base + 2]) + iz * s);
            }
            out.add(copy(quad, vertices));
        }
        return out;
    }

    public static float pushWeight(float y, FoliageShapes.Segment segment, float interactionScale, float interactionStrength) {
        float distance = segment.hanging() ? 1.0F - y : y;
        float columnY = segment.offset() + distance * interactionScale;
        float iw = FoliageVertexData.clamp01(FoliageVertexData.interactionWeight(columnY, segment.height()) * interactionStrength);
        return iw * iw * (3.0F - 2.0F * iw);
    }

    private static BakedQuad copy(BakedQuad quad, int[] vertices) {
        return new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion());
    }
}
