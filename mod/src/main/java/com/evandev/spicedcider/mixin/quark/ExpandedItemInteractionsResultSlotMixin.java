package com.evandev.spicedcider.mixin.quark;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.violetmoon.quark.content.management.module.ExpandedItemInteractionsModule;

@IfModLoaded("quark")
@Mixin(value = ExpandedItemInteractionsModule.class, remap = false)
public class ExpandedItemInteractionsResultSlotMixin {

    @Inject(method = "armorOverride", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$notFromResultSlots(ItemStack stack, ItemStack incoming, Slot slot, ClickAction action, Player player, boolean simulate, CallbackInfoReturnable<Boolean> cir) {
        if (!slot.mayPlace(stack)) cir.setReturnValue(false);
    }
}
