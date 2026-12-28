package com.evandev.spicedcider.mixin.minecraft;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(Enchantment.class)
public class EnchantmentUnbreakableMixin {

    @ModifyReturnValue(method = "isSupportedItem", at = @At("RETURN"))
    private boolean spicedcider$noDurabilityOnUnbreakable(boolean supported, ItemStack stack) {
        if (!supported || !stack.has(DataComponents.UNBREAKABLE) && stack.has(DataComponents.MAX_DAMAGE)) return supported;
        Enchantment enchantment = (Enchantment) (Object) this;
        return !enchantment.definition().supportedItems().unwrapKey().equals(Optional.of(ItemTags.DURABILITY_ENCHANTABLE));
    }
}
