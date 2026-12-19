package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.content.flowers.FlowerClusters;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FlowerBlock.class)
public abstract class FlowerClusterShapeMixin {
    @ModifyReturnValue(method = "getShape", at = @At("RETURN"))
    private VoxelShape spicedcider$clusterShape(VoxelShape shape, BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int count = FlowerClusters.count(state);
        return count > 1 ? FlowerClusters.shape(count, shape) : shape;
    }
}
