package com.evandev.spicedcider.mixin.offgrid;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.tazer.offgrid.world.Surfaces;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("offgrid")
@Mixin(value = Surfaces.class, remap = false)
public class SurfacesHangFromPostMixin {

    @WrapOperation(method = {"offsetFor", "hangingOffsetsFor"}, at = @At(value = "INVOKE", target = "Ldev/tazer/offgrid/world/Surfaces$Surface;outline()Lnet/minecraft/world/phys/shapes/VoxelShape;"))
    private static VoxelShape spicedcider$hangFromPost(Surfaces.Surface surface, Operation<VoxelShape> original,
                                                       @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos,
                                                       @Local(argsOnly = true) Direction face) {
        if (face == Direction.DOWN) {
            Block block = level.getBlockState(pos).getBlock();
            if (block instanceof CrossCollisionBlock || block instanceof WallBlock) {
                return block.defaultBlockState().getShape(level, pos);
            }
        }
        return original.call(surface);
    }
}
