package com.evandev.spicedcider.mixin.armorstatues;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@IfModLoaded("armorstatues")
@Mixin(targets = "fuzs.armorstatues.client.handler.ArmorStandTooltipHandler", remap = false)
public class ArmorStandTooltipMixin {

    @Inject(method = "onItemTooltip", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$noUsageTooltip(ItemStack stack, List<Component> lines, Item.TooltipContext context, Player player, TooltipFlag flag, CallbackInfo ci) {
        if (SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.hideArmorStandHint, false)) ci.cancel();
    }
}
