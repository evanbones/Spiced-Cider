package com.evandev.spicedcider.compat.create.framedpipe;

import com.simibubi.create.content.fluids.PipeAttachmentModel;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FrameBlock;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FramedPipeModel extends BakedModelWrapper<BakedModel> {
    private final PipeAttachmentModel pipe;

    public FramedPipeModel(BakedModel original) {
        super(original);
        pipe = PipeAttachmentModel.withAO(original);
    }

    private BakedModel delegate(@Nullable BlockState state) {
        return state != null && state.hasProperty(FrameBlock.HAS_BLOCK) && state.getValue(FrameBlock.HAS_BLOCK) ? originalModel : pipe;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData blockEntityData) {
        return delegate(state).getModelData(level, pos, state, blockEntityData);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData data, @Nullable RenderType renderType) {
        return delegate(state).getQuads(state, side, rand, data, renderType);
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        return delegate(state).getRenderTypes(state, rand, data);
    }
}
