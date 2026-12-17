package com.evandev.spicedcider.mixin.supplementaries;

import com.evandev.spicedcider.content.handler.WrenchConnections;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.supplementaries.common.items.WrenchItem;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("supplementaries")
@Mixin(WrenchItem.class)
public class WrenchConnectionsMixin {
    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void spicedcider$toggleConnection(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        InteractionResult result = WrenchConnections.use(context);
        if (result != null) cir.setReturnValue(result);
    }
}
