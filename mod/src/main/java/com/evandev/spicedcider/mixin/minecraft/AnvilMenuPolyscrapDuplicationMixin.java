package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.content.smithing.PolyscrapDuplication;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuPolyscrapDuplicationMixin {

    @WrapOperation(method = "onTake", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/Container;setItem(ILnet/minecraft/world/item/ItemStack;)V", ordinal = 0))
    private void spicedcider$keepDuplicatedItem(Container container, int slot, ItemStack stack, Operation<Void> original) {
        if (PolyscrapDuplication.matches(container.getItem(0), container.getItem(1))) return;
        original.call(container, slot, stack);
    }
}
