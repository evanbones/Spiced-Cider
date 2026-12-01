package com.evandev.spicedcider.mixin.nomansland;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("nomansland")
@Mixin(targets = {
        "com.farcr.nomansland.common.block.torches.ExtinguishedTorchBlock",
        "com.farcr.nomansland.common.block.torches.ExtinguishedWallTorchBlock"
}, remap = false)
public abstract class ExtinguishedTorchFlowMixin implements LiquidBlockContainer {

    @Override
    public boolean canPlaceLiquid(@Nullable Player player, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
        return !state.getValue(BlockStateProperties.WATERLOGGED);
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {
        if (state.getValue(BlockStateProperties.WATERLOGGED)) return false;
        if (fluidState.getType() == Fluids.WATER) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(BlockStateProperties.WATERLOGGED, true), 3);
                level.scheduleTick(pos, fluidState.getType(), fluidState.getType().getTickDelay(level));
            }
            return true;
        }
        if (!level.isClientSide()) {
            if (fluidState.is(FluidTags.LAVA)) {
                level.levelEvent(1501, pos, 0);
            } else {
                Block.dropResources(state, level, pos, null);
            }
            level.setBlock(pos, fluidState.createLegacyBlock(), 3);
        }
        return true;
    }
}
