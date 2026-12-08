package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GrindstoneMenu.class)
public abstract class GrindstoneMenuNoMergingMixin {

    @WrapOperation(method = "computeResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/GrindstoneMenu;mergeItems(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack spicedcider$noMerging(GrindstoneMenu menu, ItemStack input, ItemStack additional, Operation<ItemStack> original) {
        if (input.isDamageableItem() && SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.grindstoneNoMerging, false)) return ItemStack.EMPTY;
        return original.call(menu, input, additional);
    }
}
