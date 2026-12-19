package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.content.flowers.FlowerClusters;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class FlowerClusterOffsetMixin {
    @ModifyReturnValue(method = "getOffset", at = @At("RETURN"))
    private Vec3 spicedcider$centreCluster(Vec3 offset, BlockGetter level, BlockPos pos) {
        if (offset == Vec3.ZERO) return offset;
        return FlowerClusters.count((BlockState) (Object) this) > 1 ? Vec3.ZERO : offset;
    }
}
