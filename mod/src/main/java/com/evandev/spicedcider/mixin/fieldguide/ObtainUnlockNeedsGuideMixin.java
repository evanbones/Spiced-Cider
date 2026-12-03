package com.evandev.spicedcider.mixin.fieldguide;

import com.evandev.fieldguide.api.EntryUnlockData;
import com.evandev.spicedcider.compat.fieldguide.FieldGuideCarry;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("fieldguide")
@Mixin(targets = "com.evandev.fieldguide.server.progress.PlayerFieldGuideProgress", remap = false)
public class ObtainUnlockNeedsGuideMixin {

    @Inject(method = "tryUnlock", at = @At("HEAD"), cancellable = true)
    private void spicedcider$needsGuide(ServerPlayer player, ResourceLocation triggeredId, String variantId, EntryUnlockData.UnlockTrigger trigger, CallbackInfo ci) {
        if ((trigger == EntryUnlockData.UnlockTrigger.OBTAIN || trigger == EntryUnlockData.UnlockTrigger.SCAN) && !FieldGuideCarry.carriesGuide(player)) ci.cancel();
    }
}
