package com.evandev.spicedcider.util;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

public class UnbreakableRemainders {

    public static NonNullList<ItemStack> restore(RecipeInput input, NonNullList<ItemStack> remaining, Level level) {
        if (!(level instanceof ServerLevel server)) return remaining;
        int size = Math.min(input.size(), remaining.size());
        for (int i = 0; i < size; i++) {
            ItemStack tool = input.getItem(i);
            ItemStack left = remaining.get(i);
            if (left.isEmpty() || !tool.isDamageableItem() || !left.is(tool.getItem())) continue;
            if (left.getDamageValue() <= tool.getDamageValue()) continue;
            if (tool.has(DataComponents.UNBREAKABLE) || EnchantmentHelper.processDurabilityChange(server, tool, 1) == 0) {
                left.setDamageValue(tool.getDamageValue());
            }
        }
        return remaining;
    }
}
