package com.evandev.spicedcider.mixin.spelunkery;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.ordana.spelunkery.blocks.ChannelBlock;
import com.ordana.spelunkery.blocks.ChannelSluiceBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("spelunkery")
@Mixin(ChannelBlock.class)
public abstract class ChannelWallRestoreMixin {
    @ModifyReturnValue(method = "updateShape", at = @At("RETURN"))
    private BlockState spicedcider$restoreWall(BlockState result, BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (!direction.getAxis().isHorizontal() || !neighborState.isAir() || !(result.getBlock() instanceof ChannelBlock)) return result;
        BooleanProperty wall = ChannelBlock.PROPERTY_BY_DIRECTION.get(direction);
        if (!result.hasProperty(wall) || result.getValue(wall)) return result;
        BooleanProperty grate = ChannelSluiceBlock.GRATE_PROPERTY_BY_DIRECTION.get(direction);
        if (grate != null && result.hasProperty(grate) && result.getValue(grate)) return result;
        return result.setValue(wall, true);
    }
}
