package com.evandev.spicedcider.mixin.spelunkery;

import com.evandev.spicedcider.compat.spelunkery.ChannelWater;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.ordana.spelunkery.blocks.ChannelBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("spelunkery")
@Mixin(ChannelBlock.class)
public abstract class ChannelWaterTickMixin extends Block {
    public ChannelWaterTickMixin(Properties properties) {
        super(properties);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void spicedcider$updateWater(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        ChannelWater.update(level, pos);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        ChannelWater.update(level, pos);
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        return ChannelWater.kind(state) == ChannelWater.Kind.LAVA ? 15 : state.getLightEmission();
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide && !oldState.is(state.getBlock())) level.scheduleTick(pos, this, 1);
    }
}
