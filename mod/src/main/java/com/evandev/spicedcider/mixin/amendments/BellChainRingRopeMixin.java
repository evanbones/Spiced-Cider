package com.evandev.spicedcider.mixin.amendments;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import vectorwing.farmersdelight.common.block.RopeBlock;

@IfModLoaded("amendments")
@IfModLoaded("farmersdelight")
@Mixin(targets = "net.mehvahdjukaar.amendments.events.behaviors.BellChainRing")
public abstract class BellChainRingRopeMixin {
    @ModifyReturnValue(method = "appliesToBlock", at = @At("RETURN"))
    private boolean spicedcider$farmersDelightRope(boolean original, Block block) {
        return original || block instanceof RopeBlock;
    }

    @ModifyReturnValue(method = "isRope", at = @At("RETURN"))
    private static boolean spicedcider$farmersDelightRopeState(boolean original, BlockState state) {
        return original || state.getBlock() instanceof RopeBlock;
    }
}
