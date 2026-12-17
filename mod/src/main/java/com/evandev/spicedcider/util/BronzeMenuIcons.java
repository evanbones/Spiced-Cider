package com.evandev.spicedcider.util;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Map;

public class BronzeMenuIcons {
    private static final Map<Item, ResourceLocation> BRONZE = Map.of(
            Items.IRON_SWORD, ResourceLocation.fromNamespaceAndPath("modestmining", "bronze_sword"),
            Items.IRON_CHESTPLATE, ResourceLocation.fromNamespaceAndPath("modestmining", "bronze_chestplate"));

    public static ItemStack swap(ItemStack stack) {
        ResourceLocation id = BRONZE.get(stack.getItem());
        if (id == null || !SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.bronzeMenuIcons, false)) return stack;
        return BuiltInRegistries.ITEM.getOptional(id).map(ItemStack::new).orElse(stack);
    }
}
