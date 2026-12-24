package com.evandev.spicedcider.mixin.everycomp;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.every_compat.common_classes.CompatChestBlockRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("everycomp")
@Mixin(value = CompatChestBlockRenderer.class, remap = false)
public class CompatChristmasChestMixin {
    @ModifyExpressionValue(method = "getMaterial(Lnet/mehvahdjukaar/every_compat/common_classes/CompatChestBlockEntity;Lnet/minecraft/world/level/block/state/properties/ChestType;)Lnet/minecraft/client/resources/model/Material;", at = @At(value = "FIELD", target = "Lnet/mehvahdjukaar/every_compat/common_classes/CompatChestBlockRenderer;isChristmas:Z"))
    private boolean spicedcider$noChristmasChests(boolean christmas) {
        return christmas && !SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.noChristmasChests, false);
    }
}
