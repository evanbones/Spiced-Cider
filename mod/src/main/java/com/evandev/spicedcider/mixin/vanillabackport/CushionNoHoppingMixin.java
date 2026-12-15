package com.evandev.spicedcider.mixin.vanillabackport;

import com.blackgear.vanillabackport.common.level.entities.decoration.Cushion;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("vanillabackport")
@Mixin(Cushion.class)
public class CushionNoHoppingMixin {

    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void spicedcider$noHopping(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (player.getVehicle() instanceof Cushion && player.getVehicle() != (Object) this
                && SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.noCushionHopping, false)) {
            cir.setReturnValue(InteractionResult.PASS);
        }
    }
}
