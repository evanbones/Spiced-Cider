package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.content.handler.GrindstoneSharpeningEvents;
import com.evandev.spicedcider.registry.ModDataComponents;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Item.class)
public abstract class ItemSharpenedBarMixin {

    @ModifyExpressionValue(method = {"getBarWidth", "getBarColor"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item;getMaxDamage(Lnet/minecraft/world/item/ItemStack;)I"))
    private int spicedcider$sharpened(int original, ItemStack stack) {
        return original > 0 && stack.has(ModDataComponents.SHARPENED.get())
                ? GrindstoneSharpeningEvents.sharpenedMaxDamage(original) : original;
    }
}
