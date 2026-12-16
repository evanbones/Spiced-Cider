package com.evandev.spicedcider.content.food;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class SlicedFoods {
    private static final ResourceLocation CUTTING = ResourceLocation.fromNamespaceAndPath("farmersdelight", "cutting");

    private static final Set<String> SLICE_PROPERTIES = Set.of("bites", "slices");
    private static final Set<String> PORTION_PROPERTIES = Set.of("chunks");

    public record Slices(ItemStack slice, int count, boolean sliced) {
    }

    @Nullable
    private static RecipeManager cachedFor;
    private static int cachedSize = -1;
    private static Map<Item, Slices> slices = Map.of();

    public static Optional<Slices> of(Block block) {
        Item item = block.asItem();
        if (item == Items.AIR && (block instanceof CakeBlock || block instanceof CandleCakeBlock)) item = Items.CAKE;
        return of(item);
    }

    public static Optional<Slices> of(Item item) {
        if (!(item instanceof BlockItem) || !FoodTiers.enabled()) return Optional.empty();
        FoodIngredientCounts.Source source = FoodIngredientCounts.source();
        if (source == null) return Optional.empty();
        synchronized (SlicedFoods.class) {
            int size = source.recipes().getRecipes().size();
            if (source.recipes() != cachedFor || size != cachedSize) {
                slices = index(source);
                cachedFor = source.recipes();
                cachedSize = size;
            }
            return Optional.ofNullable(slices.get(item));
        }
    }

    private static Map<Item, Slices> index(FoodIngredientCounts.Source source) {
        Map<Item, Slices> found = new HashMap<>();
        for (RecipeHolder<?> holder : source.recipes().getRecipes()) {
            if (!CUTTING.equals(BuiltInRegistries.RECIPE_TYPE.getKey(holder.value().getType()))) continue;
            ItemStack result;
            try {
                result = holder.value().getResultItem(source.registries());
            } catch (RuntimeException e) {
                continue;
            }
            if (result == null || result.getCount() < 2 || !FoodTiers.get().tierOf(result).isPresent()) continue;
            List<Ingredient> inputs = holder.value().getIngredients().stream().filter(ingredient -> !ingredient.isEmpty()).toList();
            if (inputs.size() != 1) continue;
            for (ItemStack whole : inputs.getFirst().getItems()) {
                if (!(whole.getItem() instanceof BlockItem block) || whole.has(DataComponents.FOOD)) continue;
                IntegerProperty bites = biteProperty(block.getBlock());
                if (bites != null) {
                    found.putIfAbsent(whole.getItem(), new Slices(result.copyWithCount(1), bites.getPossibleValues().size(), SLICE_PROPERTIES.contains(bites.getName())));
                } else if (block.getBlock() instanceof CakeBlock) {
                    found.putIfAbsent(whole.getItem(), new Slices(result.copyWithCount(1), result.getCount(), true));
                }
            }
        }
        return found;
    }

    @Nullable
    private static IntegerProperty biteProperty(Block block) {
        for (Property<?> property : block.getStateDefinition().getProperties()) {
            if (property instanceof IntegerProperty bites && (SLICE_PROPERTIES.contains(bites.getName()) || PORTION_PROPERTIES.contains(bites.getName()))) {
                return bites;
            }
        }
        return null;
    }
}
