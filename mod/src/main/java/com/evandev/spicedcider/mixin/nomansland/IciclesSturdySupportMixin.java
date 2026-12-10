package com.evandev.spicedcider.mixin.nomansland;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("nomansland")
@Mixin(targets = "com.farcr.nomansland.common.block.IciclesBlock")
public class IciclesSturdySupportMixin {
    @ModifyReturnValue(method = "canSurvive", at = @At("RETURN"))
    private boolean spicedcider$sturdySupport(boolean original, BlockState state, LevelReader level, BlockPos pos) {
        if (original || !(level instanceof Level)) {
            return original;
        }
        Direction tip = state.getValue(BlockStateProperties.VERTICAL_DIRECTION);
        BlockPos support = pos.relative(tip.getOpposite());
        return level.getBlockState(support).isFaceSturdy(level, support, tip);
    }
}
