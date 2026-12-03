package com.evandev.spicedcider.client.windfx.model;

import com.evandev.spicedcider.client.windfx.foliage.FoliageProfile;
import com.evandev.spicedcider.client.windfx.foliage.FoliageProfiles;
import com.evandev.spicedcider.client.windfx.foliage.FoliageShapes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class FoliageModel extends BakedModelWrapper<BakedModel> {
    public static final ModelProperty<FoliageData> DATA = new ModelProperty<>();
    private static final ChunkRenderTypeSet CUTOUT_MIPPED = ChunkRenderTypeSet.of(RenderType.cutoutMipped());

    public FoliageModel(BakedModel original) {
        super(original);
    }

    public BakedModel original() {
        return originalModel;
    }

    @Override
    public @NotNull ModelData getModelData(@NotNull BlockAndTintGetter level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull ModelData modelData) {
        ModelData base = super.getModelData(level, pos, state, modelData);
        if (!FoliageMeshing.active()) return base;
        FoliageData data = FoliageData.compute(level, pos, state, FoliageShapes.effectiveState(level, pos, state));
        return data == null ? base : base.derive().with(DATA, data).build();
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource rand) {
        return super.getQuads(state, side, rand);
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource rand, @NotNull ModelData extraData, @Nullable RenderType renderType) {
        List<BakedQuad> quads = super.getQuads(state, side, rand, extraData, renderType);
        return FoliageMeshing.active() ? process(quads, state, extraData.get(DATA)) : quads;
    }

    @Override
    public @NotNull ChunkRenderTypeSet getRenderTypes(@NotNull BlockState state, @NotNull RandomSource rand, @NotNull ModelData data) {
        FoliageData foliage = data.get(DATA);
        if (foliage != null && foliage.markers() && foliage.leafSnow() && state.getBlock() instanceof SnowLayerBlock) return CUTOUT_MIPPED;
        return super.getRenderTypes(state, rand, data);
    }

    private static List<BakedQuad> process(List<BakedQuad> quads, @Nullable BlockState state, @Nullable FoliageData data) {
        if (state == null || quads.isEmpty()) return quads;
        FoliageProfile profile = FoliageProfiles.get(state);
        if (profile == null && !(state.getBlock() instanceof SnowLayerBlock)) return quads;
        if (data == null || (profile != null && (data.profile() == null || !data.profile().id().equals(profile.id())))) {
            data = FoliageData.fallback(state);
            if (data == null) return quads;
        }
        return FoliageQuads.apply(quads, state, profile, data);
    }
}
