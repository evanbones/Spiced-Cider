package com.evandev.spicedcider.compat.create.oven;

import com.baisylia.culturaldelights.recipes.OvenRecipe;
import com.baisylia.culturaldelights.recipes.OvenShapedRecipe;
import com.simibubi.create.content.logistics.filter.FilterItemStack;
import com.simibubi.create.foundation.recipe.RecipeFinder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class OvenRecipes {
    private static final Object CACHE_KEY = new Object();
    private static volatile Accepted accepted;
    private static final Set<ResourceLocation> TYPES = Set.of(
            ResourceLocation.withDefaultNamespace("smoking"),
            ResourceLocation.fromNamespaceAndPath("culturaldelights", "baking"),
            ResourceLocation.fromNamespaceAndPath("culturaldelights", "baking_shaped"),
            ResourceLocation.fromNamespaceAndPath("cookscollection", "baking"),
            ResourceLocation.fromNamespaceAndPath("cookscollection", "baking_shaped"),
            ResourceLocation.fromNamespaceAndPath("clayworks", "baking"));

    private record Accepted(List<RecipeHolder<? extends Recipe<?>>> recipes, Set<Item> items) {
    }

    public static List<RecipeHolder<? extends Recipe<?>>> all(Level level) {
        return RecipeFinder.get(CACHE_KEY, level, holder -> TYPES.contains(BuiltInRegistries.RECIPE_TYPE.getKey(holder.value().getType())));
    }

    public static List<Recipe<?>> matching(Level level, FilterItemStack filter) {
        return all(level).stream().<Recipe<?>>map(RecipeHolder::value)
                .filter(recipe -> filter.isEmpty() || filter.test(level, recipe.getResultItem(level.registryAccess())))
                .sorted(Comparator.comparingInt((Recipe<?> recipe) -> -ingredients(recipe).size()))
                .toList();
    }

    public static List<Ingredient> ingredients(Recipe<?> recipe) {
        return recipe.getIngredients().stream().filter(ingredient -> !ingredient.isEmpty()).toList();
    }

    public static int cookTime(Recipe<?> recipe) {
        if (recipe instanceof AbstractCookingRecipe cooking) return cooking.getCookingTime();
        return ModList.get().isLoaded("culturaldelights") ? OvenTimes.of(recipe) : 200;
    }

    public static boolean isIngredient(Level level, ItemStack stack) {
        List<RecipeHolder<? extends Recipe<?>>> recipes = all(level);
        Accepted known = accepted;
        if (known == null || known.recipes() != recipes) {
            Set<Item> items = new HashSet<>();
            for (RecipeHolder<? extends Recipe<?>> holder : recipes) {
                for (Ingredient ingredient : ingredients(holder.value())) {
                    for (ItemStack option : ingredient.getItems()) items.add(option.getItem());
                }
            }
            known = new Accepted(recipes, items);
            accepted = known;
        }
        return known.items().contains(stack.getItem());
    }

    private static class OvenTimes {
        static int of(Recipe<?> recipe) {
            if (recipe instanceof OvenRecipe oven) return oven.getCookTime();
            if (recipe instanceof OvenShapedRecipe shaped) return shaped.getCookTime();
            return 200;
        }
    }
}
