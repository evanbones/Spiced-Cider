package com.evandev.spicedcider.mixin.blueprint;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.teamabnormals.blueprint.client.renderer.block.BlueprintChestBlockEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("blueprint")
@Mixin(value = BlueprintChestBlockEntityRenderer.class, remap = false)
public class BlueprintChristmasChestMixin {
    @ModifyExpressionValue(method = "getChestMaterial", at = @At(value = "FIELD", target = "Lcom/teamabnormals/blueprint/client/renderer/block/BlueprintChestBlockEntityRenderer;isChristmas:Z"))
    private boolean spicedcider$noChristmasChests(boolean christmas) {
        return christmas && !SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.noChristmasChests, false);
    }
}
