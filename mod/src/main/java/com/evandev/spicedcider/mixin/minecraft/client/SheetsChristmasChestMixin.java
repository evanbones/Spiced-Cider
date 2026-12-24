package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.client.renderer.Sheets;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Sheets.class)
public class SheetsChristmasChestMixin {
    @ModifyVariable(method = "chooseMaterial(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/level/block/state/properties/ChestType;Z)Lnet/minecraft/client/resources/model/Material;", at = @At("HEAD"), argsOnly = true)
    private static boolean spicedcider$noChristmasChests(boolean holiday) {
        return holiday && !SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.noChristmasChests, false);
    }
}
