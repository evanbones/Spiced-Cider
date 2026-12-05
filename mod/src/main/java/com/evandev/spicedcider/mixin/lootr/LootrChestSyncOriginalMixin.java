package com.evandev.spicedcider.mixin.lootr;

import com.evandev.spicedcider.compat.lootr.LootrOriginalChest;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import noobanidus.mods.lootr.common.block.entity.LootrChestBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("lootr")
@Mixin(LootrChestBlockEntity.class)
public abstract class LootrChestSyncOriginalMixin {
    @Inject(method = "getUpdateTag", at = @At("RETURN"))
    private void spicedcider$syncOriginal(HolderLookup.Provider provider, CallbackInfoReturnable<CompoundTag> cir) {
        LootrOriginalChest.addToUpdateTag((LootrChestBlockEntity) (Object) this, cir.getReturnValue());
    }
}
