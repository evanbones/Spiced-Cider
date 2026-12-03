package com.evandev.spicedcider.content.smithing;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class PolyscrapDuplication {

    public static final TagKey<Item> DUPLICABLE = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("spicedcider", "polyscrap_duplicable"));
    public static final TagKey<Item> POLYSCRAP = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "gems/zirconia"));

    public static boolean matches(ItemStack left, ItemStack right) {
        return !left.isEmpty() && left.is(DUPLICABLE) && right.is(POLYSCRAP);
    }

    public static ItemStack result(ItemStack left) {
        return left.copyWithCount(1);
    }
}
