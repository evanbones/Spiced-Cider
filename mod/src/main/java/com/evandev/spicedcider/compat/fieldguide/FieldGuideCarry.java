package com.evandev.spicedcider.compat.fieldguide;

import com.evandev.spicedcider.compat.curios.CuriosCompat;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;

public class FieldGuideCarry {
    private static final ResourceLocation FIELD_GUIDE = ResourceLocation.fromNamespaceAndPath("fieldguide", "field_guide");
    private static final int MAX_DEPTH = 4;

    public static boolean carriesGuide(Player player) {
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (containsGuide(inventory.getItem(i), 0)) return true;
        }
        if (containsGuide(player.containerMenu.getCarried(), 0)) return true;
        return !CuriosCompat.findEquipped(player, stack -> containsGuide(stack, 0)).isEmpty();
    }

    private static boolean containsGuide(ItemStack stack, int depth) {
        if (stack.isEmpty()) return false;
        if (BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(FIELD_GUIDE)) return true;
        if (depth >= MAX_DEPTH) return false;
        BundleContents bundle = stack.get(DataComponents.BUNDLE_CONTENTS);
        if (bundle != null) {
            for (ItemStack inner : bundle.items()) {
                if (containsGuide(inner, depth + 1)) return true;
            }
        }
        ItemContainerContents container = stack.get(DataComponents.CONTAINER);
        if (container != null) {
            for (ItemStack inner : container.nonEmptyItems()) {
                if (containsGuide(inner, depth + 1)) return true;
            }
        }
        return false;
    }
}
