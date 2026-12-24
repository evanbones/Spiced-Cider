package com.evandev.spicedcider.mixin.obe;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import fr.madu59.obe.client.util.blockentity.ChestUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("obe")
@Mixin(value = ChestUtil.class, remap = false)
public class ChestUtilChristmasMixin {
    @ModifyReturnValue(method = "isXmas", at = @At("RETURN"))
    private static boolean spicedcider$noChristmasChests(boolean christmas) {
        return christmas && !SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.noChristmasChests, false);
    }
}
