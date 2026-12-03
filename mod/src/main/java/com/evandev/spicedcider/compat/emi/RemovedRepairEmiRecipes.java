package com.evandev.spicedcider.compat.emi;

import com.evandev.spicedcider.compat.reliableremover.ReliableRemoverCompat;
import com.evandev.spicedcider.util.RemovedRepairItems;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.recipe.EmiAnvilRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Arrays;
import java.util.List;

public final class RemovedRepairEmiRecipes {

    public static void register(EmiRegistry registry) {
        if (!ReliableRemoverCompat.isLoaded()) return;
        for (Item item : BuiltInRegistries.ITEM) {
            if (ReliableRemoverCompat.isRemoved(item)) continue;
            Ingredient ingredient = repairIngredient(item);
            if (ingredient == null || Arrays.stream(ingredient.getItems()).noneMatch(stack -> ReliableRemoverCompat.isRemoved(stack.getItem()))) continue;
            List<ItemStack> materials = RemovedRepairItems.displayItems(ingredient);
            if (materials.isEmpty()) continue;
            ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath("spicedcider", "/anvil/repairing/material/" + key.getNamespace() + "/" + key.getPath());
            registry.addRecipe(new EmiAnvilRecipe(EmiStack.of(item), EmiIngredient.of(materials.stream().map(EmiStack::of).toList()), id));
        }
    }

    private static Ingredient repairIngredient(Item item) {
        if (item instanceof TieredItem tiered) return tiered.getTier().getRepairIngredient();
        if (item instanceof ArmorItem armor) return armor.getMaterial().value().repairIngredient().get();
        return null;
    }
}
