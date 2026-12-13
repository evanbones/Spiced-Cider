package com.evandev.spicedcider.mixin.minecraft;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(IronBarsBlock.class)
public class IronBarsStairSideMixin {

    @WrapOperation(method = {"getStateForPlacement", "updateShape"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;isFaceSturdy(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z"))
    private boolean spicedcider$attachToStairSides(BlockState state, BlockGetter level, BlockPos pos, Direction face, Operation<Boolean> original) {
        if (original.call(state, level, pos, face)) return true;
        return state.getBlock() instanceof StairBlock
                && face.getAxis().isHorizontal()
                && face.getAxis() != state.getValue(StairBlock.FACING).getAxis();
    }
}
