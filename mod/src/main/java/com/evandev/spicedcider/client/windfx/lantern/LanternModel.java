package com.evandev.spicedcider.client.windfx.lantern;

import com.evandev.spicedcider.client.windfx.WindFx;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IQuadTransformer;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LanternModel extends BakedModelWrapper<BakedModel> {
    static final ModelProperty<Integer> MODE = new ModelProperty<>();
    static final int HIDDEN = -1;
    private static final int LEVELS = 16;
    private static final Map<BakedQuad, BakedQuad[]> MARKED = new ConcurrentHashMap<>();

    private final LanternBlocks.Kind kind;

    public LanternModel(BakedModel original, LanternBlocks.Kind kind) {
        super(original);
        this.kind = kind;
    }

    public static void clearCache() {
        MARKED.clear();
    }

    @Override
    public @NotNull ModelData getModelData(@NotNull BlockAndTintGetter level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull ModelData data) {
        ModelData base = super.getModelData(level, pos, state, data);
        if (!LanternAssemblies.gate()) return base;
        if (kind == LanternBlocks.Kind.LANTERN) {
            if (!LanternBlocks.isHangingLantern(state)) return base;
            if (LanternBlocks.isVerticalChain(level.getBlockState(pos.above()))) {
                LanternAssemblies.registerHidden(pos);
                return base.derive().with(MODE, HIDDEN).build();
            }
            boolean water = LanternBlocks.inWater(state);
            float exposure = water ? 0.0F : WindFx.exposure(level, pos);
            return base.derive().with(MODE, LanternMarker.alpha(exposure, water)).build();
        }
        if (!LanternBlocks.isVerticalChain(state)) return base;
        if (!LanternRuns.attached(pos)) return base;
        return base.derive().with(MODE, HIDDEN).build();
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource rand, @NotNull ModelData data, @Nullable RenderType renderType) {
        Integer mode = data.get(MODE);
        if (mode == null) return super.getQuads(state, side, rand, data, renderType);
        if (mode == HIDDEN) return List.of();
        List<BakedQuad> quads = super.getQuads(state, side, rand, data, renderType);
        if (quads.isEmpty()) return quads;
        List<BakedQuad> marked = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) marked.add(marked(quad, mode));
        return marked;
    }

    private static BakedQuad marked(BakedQuad quad, int alpha) {
        int index = alpha - LanternMarker.WATER_ALPHA;
        if (index < 0 || index >= LEVELS) return quad;
        BakedQuad[] copies = MARKED.computeIfAbsent(quad, q -> new BakedQuad[LEVELS]);
        BakedQuad copy = copies[index];
        if (copy == null) {
            int[] vertices = quad.getVertices().clone();
            for (int offset = IQuadTransformer.COLOR; offset < vertices.length; offset += IQuadTransformer.STRIDE) {
                vertices[offset] = vertices[offset] & 0x00FFFFFF | alpha << 24;
            }
            copy = new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion());
            copies[index] = copy;
        }
        return copy;
    }
}
