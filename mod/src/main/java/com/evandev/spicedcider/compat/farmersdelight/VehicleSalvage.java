package com.evandev.spicedcider.compat.farmersdelight;

import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MinecartItem;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
import vectorwing.farmersdelight.common.crafting.ingredient.ChanceResult;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class VehicleSalvage {
    public record Split(ItemStack cargo, ItemStack vehicle) {
    }

    private static final Split NONE = new Split(ItemStack.EMPTY, ItemStack.EMPTY);
    private static final Map<Item, Split> CACHE = new HashMap<>();
    @Nullable
    private static RecipeManager cachedFor;

    @Nullable
    public static synchronized Split split(ItemStack stack) {
        if (!isVehicle(stack)) return null;
        RecipeManager recipes = recipes();
        if (recipes == null) return null;
        if (recipes != cachedFor) {
            CACHE.clear();
            cachedFor = recipes;
        }
        Split split = CACHE.computeIfAbsent(stack.getItem(), item -> find(recipes, stack));
        return split == NONE ? null : split;
    }

    private static Split find(RecipeManager recipes, ItemStack stack) {
        for (RecipeHolder<CuttingBoardRecipe> holder : recipes.getAllRecipesFor(ModRecipeTypes.CUTTING.get())) {
            CuttingBoardRecipe recipe = holder.value();
            if (recipe.getIngredients().size() != 1 || !recipe.getIngredients().getFirst().test(stack)) continue;
            List<ChanceResult> results = recipe.getRollableResults();
            if (results.size() != 2 || results.stream().anyMatch(result -> result.chance() < 1.0F)) continue;
            ItemStack first = results.get(0).stack();
            ItemStack second = results.get(1).stack();
            if (isVehicle(first) && !isVehicle(second)) return new Split(second.copy(), first.copy());
            if (isVehicle(second) && !isVehicle(first)) return new Split(first.copy(), second.copy());
        }
        return NONE;
    }

    private static boolean isVehicle(ItemStack stack) {
        return stack.getItem() instanceof BoatItem || stack.getItem() instanceof MinecartItem || stack.is(ItemTags.BOATS);
    }

    @Nullable
    private static RecipeManager recipes() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) return server.getRecipeManager();
        return FMLEnvironment.dist.isClient() ? ClientRecipes.get() : null;
    }
}
