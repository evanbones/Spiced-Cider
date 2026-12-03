package com.evandev.spicedcider.mixin.nomansland;

import com.evandev.spicedcider.registry.ModAttachments;
import com.farcr.nomansland.common.block.pots.PotContents;
import com.farcr.nomansland.common.block.pots.PotModifier;
import com.farcr.nomansland.common.blockentity.PotBlockEntity;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.EnumSet;

@IfModLoaded("nomansland")
@Mixin(PotBlockEntity.class)
public class PotBlockEntityPlacedMixin {

    @Inject(method = "applyImplicitComponents", at = @At("TAIL"))
    private void spicedcider$placedPotsAreInert(CallbackInfo ci) {
        PotBlockEntity pot = (PotBlockEntity) (Object) this;
        PotContents contents = pot.getContents();
        contents.setModifiers(EnumSet.noneOf(PotModifier.class));
        contents.setPotionTable(null, 0L);
        pot.setData(ModAttachments.PLAYER_PLACED_POT, true);
    }
}
