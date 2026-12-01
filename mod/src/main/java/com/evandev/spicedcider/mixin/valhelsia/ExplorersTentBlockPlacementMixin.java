package com.evandev.spicedcider.mixin.valhelsia;

import com.evandev.spicedcider.compat.valhelsia.TentFootprint;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.stal111.valhelsia_structures.common.block.ExplorersTentBlock;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("valhelsia_structures")
@Mixin(ExplorersTentBlock.class)
public class ExplorersTentBlockPlacementMixin {
    @ModifyReturnValue(method = "getStateForPlacement", at = @At("RETURN"))
    private BlockState spicedcider$refuseOverlap(BlockState state, @Local(argsOnly = true) BlockPlaceContext context) {
        if (state == null) return null;
        return TentFootprint.overlapsTent(context.getLevel(), context.getClickedPos(), state.getValue(ExplorersTentBlock.FACING)) ? null : state;
    }
}
