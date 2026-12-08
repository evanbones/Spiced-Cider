package com.evandev.spicedcider.mixin.spelunkery;

import com.evandev.spicedcider.compat.spelunkery.ChannelWater;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.ordana.spelunkery.blocks.ChannelBlock;
import com.ordana.spelunkery.blocks.ChannelSluiceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("spelunkery")
@Mixin({ChannelBlock.class, ChannelSluiceBlock.class})
public abstract class ChannelWaterStateMixin {
    @Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
    private void spicedcider$addWater(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo ci) {
        builder.add(ChannelWater.FLUID);
    }
}
