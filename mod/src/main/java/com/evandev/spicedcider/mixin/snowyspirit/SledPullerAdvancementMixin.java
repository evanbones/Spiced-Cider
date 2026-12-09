package com.evandev.spicedcider.mixin.snowyspirit;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.snowyspirit.SnowySpirit;
import net.mehvahdjukaar.snowyspirit.common.entity.SledEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("snowyspirit")
@Mixin(SledEntity.class)
public abstract class SledPullerAdvancementMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void spicedcider$awardPulledWithChest(CallbackInfo ci) {
        SledEntity sled = (SledEntity) (Object) this;
        if (sled.level().isClientSide() || sled.tickCount % 20 != 0 || !sled.hasPuller() || !sled.hasChest()) {
            return;
        }
        for (Entity passenger : sled.getPassengers()) {
            if (passenger instanceof ServerPlayer player) {
                Utils.awardAdvancement(player, SnowySpirit.res("adventure/sled_with_wolf"));
            }
        }
    }
}
