package com.evandev.spicedcider.content.food;

import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class FoodIngredientCounts {
    private static final float UNKNOWN = -1F;
    private static final int MAX_DEPTH = 4;

    @Nullable
    private static RecipeManager cachedFor;
    private static Map<Item, List<RecipeHolder<?>>> byResult = Map.of();
    private static final Map<Item, Float> COUNTS = new HashMap<>();

    public static float of(ItemStack stack) {
        Source source = source();
        if (source == null) return UNKNOWN;
        synchronized (COUNTS) {
            if (source.recipes() != cachedFor) rebuild(source);
            return count(stack.getItem(), source.registries(), 0, new HashSet<>());
        }
    }

    private static void rebuild(Source source) {
        cachedFor = source.recipes();
        COUNTS.clear();
        Map<Item, List<RecipeHolder<?>>> index = new HashMap<>();
        for (RecipeHolder<?> holder : source.recipes().getRecipes()) {
            ItemStack result;
            try {
                result = holder.value().getResultItem(source.registries());
            } catch (RuntimeException e) {
                continue;
            }
            if (result == null || result.isEmpty()) continue;
            index.computeIfAbsent(result.getItem(), item -> new ArrayList<>()).add(holder);
        }
        byResult = index;
    }

    private static float count(Item item, HolderLookup.Provider registries, int depth, Set<Item> visiting) {
        Float cached = COUNTS.get(item);
        if (cached != null) return cached;
        if (depth > MAX_DEPTH || !visiting.add(item)) return UNKNOWN;
        float best = UNKNOWN;
        for (RecipeHolder<?> holder : byResult.getOrDefault(item, List.of())) {
            float per = perItem(holder.value(), registries, depth, visiting);
            if (per >= 0 && (best < 0 || per < best)) best = per;
        }
        visiting.remove(item);
        if (depth == 0 || best >= 0) COUNTS.put(item, best);
        return best;
    }

    private static float perItem(Recipe<?> recipe, HolderLookup.Provider registries, int depth, Set<Item> visiting) {
        int made = Math.max(1, recipe.getResultItem(registries).getCount());
        List<Ingredient> slots = recipe.getIngredients().stream().filter(ingredient -> !ingredient.isEmpty()).toList();
        if (slots.isEmpty()) return UNKNOWN;
        int food = 0;
        for (Ingredient slot : slots) {
            if (isFood(slot)) food++;
        }
        if (food == 0 && slots.size() == 1) {
            ItemStack[] options = slots.getFirst().getItems();
            if (options.length == 0) return UNKNOWN;
            float whole = count(options[0].getItem(), registries, depth + 1, visiting);
            return whole < 0 ? UNKNOWN : whole / made;
        }
        return (float) food / made;
    }

    private static boolean isFood(Ingredient ingredient) {
        for (ItemStack option : ingredient.getItems()) {
            if (option.has(DataComponents.FOOD)) return true;
        }
        return false;
    }

    private record Source(RecipeManager recipes, HolderLookup.Provider registries) {
    }

    @Nullable
    private static Source source() {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server != null && server.isSameThread()) return new Source(server.getRecipeManager(), server.registryAccess());
        if (FMLEnvironment.dist.isClient()) {
            Source client = ClientSource.get();
            if (client != null) return client;
        }
        return server == null ? null : new Source(server.getRecipeManager(), server.registryAccess());
    }

    private static final class ClientSource {
        @Nullable
        static Source get() {
            var connection = Minecraft.getInstance().getConnection();
            if (connection == null) return null;
            return new Source(connection.getRecipeManager(), connection.registryAccess());
        }
    }
}
