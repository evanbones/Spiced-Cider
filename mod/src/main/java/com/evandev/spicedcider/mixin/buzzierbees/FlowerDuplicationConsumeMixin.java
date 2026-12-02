package com.evandev.spicedcider.mixin.buzzierbees;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.teamabnormals.buzzier_bees.core.other.BBEvents;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("buzzier_bees")
@Mixin(value = BBEvents.class, remap = false)
public class FlowerDuplicationConsumeMixin {

    @Inject(method = "renewableFlowers", at = @At("RETURN"))
    private static void spicedcider$consumeBoneMeal(BonemealEvent event, CallbackInfo ci) {
        if (!event.isCanceled() || !event.isSuccessful() || event.getLevel().isClientSide()) return;
        if (event.getPlayer() != null && event.getPlayer().hasInfiniteMaterials()) return;
        event.getStack().shrink(1);
    }
}
