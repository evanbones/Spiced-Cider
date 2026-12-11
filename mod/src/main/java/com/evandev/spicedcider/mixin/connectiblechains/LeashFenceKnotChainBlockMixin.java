package com.evandev.spicedcider.mixin.connectiblechains;

import com.evandev.connectiblechains.tag.ModTagRegistry;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded(value = "connectiblechains", minVersion = "2.6.0")
@Mixin(LeashFenceKnotEntity.class)
public class LeashFenceKnotChainBlockMixin {

    @ModifyReturnValue(method = "survives", at = @At("RETURN"))
    private boolean spicedcider$surviveOnChainBlocks(boolean survives) {
        LeashFenceKnotEntity knot = (LeashFenceKnotEntity) (Object) this;
        return survives || knot.level().getBlockState(knot.getPos()).is(ModTagRegistry.CHAIN_CONNECTIBLE);
    }
}
