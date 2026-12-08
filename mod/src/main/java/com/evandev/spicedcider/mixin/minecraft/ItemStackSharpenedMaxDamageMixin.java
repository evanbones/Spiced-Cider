package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.content.handler.GrindstoneSharpeningEvents;
import com.evandev.spicedcider.registry.ModDataComponents;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
public abstract class ItemStackSharpenedMaxDamageMixin {

    @ModifyReturnValue(method = "getMaxDamage", at = @At("RETURN"))
    private int spicedcider$sharpened(int original) {
        return original > 0 && ((ItemStack) (Object) this).has(ModDataComponents.SHARPENED.get())
                ? GrindstoneSharpeningEvents.sharpenedMaxDamage(original) : original;
    }
}
