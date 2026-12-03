package com.evandev.spicedcider.mixin.windfx.particlerain;

import com.evandev.spicedcider.client.windfx.lantern.LanternBlocks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("particlerain")
@Mixin(targets = "pigcart.particlerain.ParticleSpawner", remap = false)
public class RainSurfaceSwingingLanternMixin {
    @WrapOperation(method = "tickBlockFX", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;", ordinal = 1))
    private static VoxelShape spicedcider$skipSwingingLanterns(BlockState state, BlockGetter level, BlockPos pos, Operation<VoxelShape> original) {
        if (LanternBlocks.swinging(level, pos)) return Shapes.empty();
        return original.call(state, level, pos);
    }
}
