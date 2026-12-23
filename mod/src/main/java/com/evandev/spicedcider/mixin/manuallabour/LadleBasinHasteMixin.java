package com.evandev.spicedcider.mixin.manuallabour;

import com.evandev.spicedcider.util.HasteWork;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;

@IfModLoaded("manual_labour")
@IfModLoaded("create")
@Mixin(targets = "com.evandev.manual_labour.compat.create.impl.LadleBasinInteraction", remap = false)
public class LadleBasinHasteMixin {
    @ModifyExpressionValue(method = "onLevelTick",
            at = @At(value = "INVOKE", target = "Lcom/evandev/manual_labour/recipe/MortarProcess;processingTime()I"))
    private static int spicedcider$hasteStirring(int ticks, @Local Map.Entry<?, ?> entry) {
        return HasteWork.scaledTicks(ticks, ((LadleBasinHoldStateAccessor) entry.getValue()).spicedcider$player());
    }
}
