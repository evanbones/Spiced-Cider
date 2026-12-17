package com.evandev.spicedcider.mixin.nomansland;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.farcr.nomansland.common.block.tap.TapBlock;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("nomansland")
@Mixin(TapBlock.class)
public class TapBlockPlaceClosedMixin {

    @Inject(method = "getStateForPlacement", at = @At("RETURN"), cancellable = true)
    private void spicedcider$placeClosed(BlockPlaceContext context, CallbackInfoReturnable<BlockState> cir) {
        BlockState state = cir.getReturnValue();
        if (state == null || !SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.tapsPlaceClosed, false)) return;
        cir.setReturnValue(state.setValue(TapBlock.CLOSED, true));
    }
}
