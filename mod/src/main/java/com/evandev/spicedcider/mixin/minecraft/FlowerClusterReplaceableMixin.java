package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.content.flowers.FlowerClusters;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockBehaviour.class)
public abstract class FlowerClusterReplaceableMixin {
    @ModifyReturnValue(method = "canBeReplaced(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/item/context/BlockPlaceContext;)Z", at = @At("RETURN"))
    private boolean spicedcider$growCluster(boolean replaceable, BlockState state, BlockPlaceContext context) {
        return replaceable || FlowerClusters.canAddTo(state, context);
    }
}
