package com.evandev.spicedcider.content.charm;

import com.evandev.spicedcider.registry.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;

public class SilkGlove {

    public static ItemStack harvestTool(Player player, ItemStack tool) {
        if (!Charms.isWearing(player, ModItems.SILK_GLOVE.get())) return tool;
        ItemStack silky = tool.isEmpty() ? new ItemStack(ModItems.SILK_GLOVE.get()) : tool.copy();
        player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.SILK_TOUCH)
                .ifPresent(silkTouch -> silky.enchant(silkTouch, 1));
        return silky;
    }
}
