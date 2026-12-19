package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.content.flowers.FlowerClusters;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Block.class)
public abstract class FlowerClusterPlacementMixin {
    @ModifyReturnValue(method = "getStateForPlacement", at = @At("RETURN"))
    private BlockState spicedcider$addToCluster(BlockState placed, BlockPlaceContext context) {
        if (!((Object) this instanceof FlowerBlock)) return placed;
        return FlowerClusters.added((Block) (Object) this, placed, context);
    }
}
