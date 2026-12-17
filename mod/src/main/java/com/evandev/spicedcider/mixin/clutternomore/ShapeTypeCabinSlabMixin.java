package com.evandev.spicedcider.mixin.clutternomore;

import com.evandev.spicedcider.content.block.CabinSlabBlock;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.tazer.clutternomore.registry.ShapeType;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("clutternomore")
@Mixin(value = ShapeType.class, remap = false)
public class ShapeTypeCabinSlabMixin {
    @Inject(method = "accepts", at = @At("HEAD"), cancellable = true)
    private void spicedcider$acceptCabinSlabs(Block block, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this == ShapeType.VERTICAL_SLAB && block instanceof CabinSlabBlock) cir.setReturnValue(true);
    }
}
