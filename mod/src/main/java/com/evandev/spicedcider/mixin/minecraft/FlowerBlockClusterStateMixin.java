package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.content.flowers.FlowerClusters;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Block.class)
public abstract class FlowerBlockClusterStateMixin {
    @Inject(method = "createBlockStateDefinition", at = @At("HEAD"))
    private void spicedcider$flowerCount(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo ci) {
        if ((Object) this instanceof FlowerBlock) builder.add(FlowerClusters.FLOWERS);
    }
}
