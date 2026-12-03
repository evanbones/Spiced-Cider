package com.evandev.spicedcider.mixin.amendments;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.amendments.events.ModEvents;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@IfModLoaded("amendments")
@Mixin(ModEvents.class)
public class TorchFireMainHandMixin {
    @ModifyVariable(method = "onAttackEntity", at = @At("HEAD"), argsOnly = true)
    private static InteractionHand spicedcider$attacksUseMainHand(InteractionHand hand) {
        return InteractionHand.MAIN_HAND;
    }
}
