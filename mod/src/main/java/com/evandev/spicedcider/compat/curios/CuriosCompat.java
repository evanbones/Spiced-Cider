package com.evandev.spicedcider.compat.curios;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import java.util.List;
import java.util.function.Predicate;

public class CuriosCompat {
    private static Boolean loaded;

    public static boolean isLoaded() {
        if (loaded == null) loaded = ModList.get().isLoaded("curios");
        return loaded;
    }

    public static boolean inventorySlotsEnabled() {
        return isLoaded() && SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.curiosInventorySlots, false);
    }

    public static ItemStack findEquipped(LivingEntity entity, Predicate<ItemStack> predicate) {
        return isLoaded() ? CuriosBridge.findEquipped(entity, predicate) : ItemStack.EMPTY;
    }

    public static CurioLocation locate(LivingEntity entity, Predicate<ItemStack> predicate) {
        return isLoaded() ? CuriosBridge.locate(entity, predicate) : null;
    }

    public static ItemStack stackIn(LivingEntity entity, String identifier, int index) {
        return isLoaded() ? CuriosBridge.stackIn(entity, identifier, index) : ItemStack.EMPTY;
    }

    public static List<ItemStack> equipped(LivingEntity entity) {
        return isLoaded() ? CuriosBridge.equipped(entity) : List.of();
    }
}
