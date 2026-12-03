package com.evandev.spicedcider.compat.emi;

import cc.cassian.slime.api.SlimeColor;
import cc.cassian.slime.recipe.SlimeShapedRecipe;
import cc.cassian.slime.registry.SlimeBlocks;
import cc.cassian.slime.registry.SlimeDataComponents;
import cc.cassian.slime.registry.SlimeItems;
import cc.cassian.slime.tags.SlimeItemTags;
import cc.cassian.slime.util.SlimeHelpers;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.recipe.EmiAnvilRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;

import java.util.ArrayList;
import java.util.List;

public final class SlimeColorCraftingEmiRecipes {

    public static void register(EmiRegistry registry) {
        Comparison byColor = Comparison.compareData(stack -> stack.getItemStack().get(SlimeDataComponents.DYED_COLOR));
        registry.setDefaultComparison(Items.SLIME_BALL, byColor);
        registry.setDefaultComparison(SlimeItems.SLIME_SLING, byColor);
        registry.setDefaultComparison(SlimeItems.SLIME_BOOTS, byColor);
        registry.removeRecipes(ResourceLocation.fromNamespaceAndPath("slime_time", "/_slime_block"));
        registry.removeRecipes(ResourceLocation.fromNamespaceAndPath("slime_time", "/slime_ball"));
        registry.removeRecipes(ResourceLocation.fromNamespaceAndPath("slime_time", "/slime_boots"));
        registry.removeRecipes(ResourceLocation.fromNamespaceAndPath("emi", "/anvil/repairing/material/slime_time/slime_boots/minecraft/slime_ball"));
        List<EmiIngredient> dyedBalls = new ArrayList<>(dyedBalls());
        registry.addRecipe(new EmiAnvilRecipe(EmiStack.of(SlimeItems.SLIME_BOOTS), EmiIngredient.of(allBalls()),
                ResourceLocation.fromNamespaceAndPath("spicedcider", "/anvil/repairing/material/slime_time/slime_boots")));
        anyColorCrafting(registry);
        registry.addRecipe(new EmiInfoRecipe(dyedBalls, List.of(Component.translatable("lore.minecraft.slime_ball")),
                ResourceLocation.fromNamespaceAndPath("spicedcider", "/info/dyed_slime_balls")));
        for (RecipeHolder<CraftingRecipe> holder : registry.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            if (!(holder.value() instanceof SlimeShapedRecipe recipe)) continue;
            if (recipe.result.is(SlimeItems.SLIME_BOOTS) || recipe.result.is(Items.SLIME_BALL) || recipe.result.is(Items.SLIME_BLOCK)) continue;
            ResourceLocation id = holder.id();
            registry.addRecipe(new EmiCraftingRecipe(grid(recipe, null), EmiStack.of(recipe.result.copy()),
                    ResourceLocation.fromNamespaceAndPath("spicedcider", "/slime_crafting/" + id.getNamespace() + "/" + id.getPath()), false));
            for (SlimeColor color : SlimeColor.values()) {
                if (SlimeColor.isDefault(color)) continue;
                registry.addRecipe(new EmiCraftingRecipe(grid(recipe, color), EmiStack.of(SlimeHelpers.dye(recipe.result.copy(), color)),
                        ResourceLocation.fromNamespaceAndPath("spicedcider", "/slime_crafting/" + id.getNamespace() + "/" + id.getPath() + "/" + color.getSerializedName()), false));
            }
        }
    }

    public static List<EmiStack> dyedBalls() {
        List<EmiStack> balls = new ArrayList<>();
        for (SlimeColor color : SlimeColor.values()) {
            if (!SlimeColor.isDefault(color)) balls.add(EmiStack.of(SlimeHelpers.dye(Items.SLIME_BALL.getDefaultInstance(), color)));
        }
        return balls;
    }

    public static List<EmiStack> allBalls() {
        List<EmiStack> balls = new ArrayList<>();
        balls.add(EmiStack.of(Items.SLIME_BALL));
        balls.addAll(dyedBalls());
        return balls;
    }

    private static void anyColorCrafting(EmiRegistry registry) {
        ItemStack ball = Items.SLIME_BALL.getDefaultInstance();
        for (RecipeHolder<CraftingRecipe> holder : registry.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            CraftingRecipe recipe = holder.value();
            ResourceLocation id = holder.id();
            if (recipe instanceof SlimeShapedRecipe || recipe.isSpecial() || id.getNamespace().equals("slime_time")) continue;
            ItemStack result = recipe.getResultItem(Minecraft.getInstance().level.registryAccess());
            if (result.isEmpty() || result.is(Items.SLIME_BALL)) continue;
            List<Ingredient> ingredients = recipe.getIngredients();
            if (ingredients.stream().noneMatch(ingredient -> !ingredient.isEmpty() && ingredient.test(ball))) continue;
            List<EmiIngredient> inputs = new ArrayList<>();
            boolean shapeless = !(recipe instanceof ShapedRecipe);
            if (recipe instanceof ShapedRecipe shaped) {
                for (int row = 0; row < 3; row++) {
                    for (int col = 0; col < 3; col++) {
                        inputs.add(row < shaped.getHeight() && col < shaped.getWidth() ? anyColor(ingredients.get(row * shaped.getWidth() + col), ball) : EmiStack.EMPTY);
                    }
                }
            } else {
                for (Ingredient ingredient : ingredients) inputs.add(anyColor(ingredient, ball));
            }
            registry.removeRecipes(id);
            registry.addRecipe(new EmiCraftingRecipe(inputs, EmiStack.of(result),
                    ResourceLocation.fromNamespaceAndPath("spicedcider", "/any_slime/" + id.getNamespace() + "/" + id.getPath()), shapeless));
        }
    }

    private static EmiIngredient anyColor(Ingredient ingredient, ItemStack ball) {
        if (ingredient.isEmpty()) return EmiStack.EMPTY;
        if (!ingredient.test(ball)) return EmiIngredient.of(ingredient);
        List<EmiStack> stacks = new ArrayList<>();
        for (ItemStack stack : ingredient.getItems()) {
            stacks.add(EmiStack.of(stack));
            if (stack.is(Items.SLIME_BALL)) stacks.addAll(dyedBalls());
        }
        return EmiIngredient.of(stacks);
    }

    private static List<EmiIngredient> grid(SlimeShapedRecipe recipe, SlimeColor color) {
        List<Ingredient> ingredients = recipe.getIngredients();
        int width = recipe.getWidth();
        int height = recipe.getHeight();
        List<EmiIngredient> inputs = new ArrayList<>();
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                if (row < height && col < width) {
                    Ingredient ingredient = ingredients.get(row * width + col);
                    inputs.add(color == null ? EmiIngredient.of(ingredient) : colored(ingredient, color));
                } else {
                    inputs.add(EmiStack.EMPTY);
                }
            }
        }
        return inputs;
    }

    private static EmiIngredient colored(Ingredient ingredient, SlimeColor color) {
        if (ingredient.isEmpty()) return EmiStack.EMPTY;
        List<EmiStack> stacks = new ArrayList<>();
        boolean slimeBlock = false;
        for (ItemStack stack : ingredient.getItems()) {
            if (stack.is(SlimeItemTags.DYEABLE_SLIME)) {
                stacks.add(EmiStack.of(SlimeHelpers.dye(stack, color)));
            } else if (isSlimeBlock(stack)) {
                slimeBlock = true;
            }
        }
        if (slimeBlock) stacks.add(EmiStack.of(SlimeHelpers.dye(Items.SLIME_BLOCK.getDefaultInstance(), color)));
        return stacks.isEmpty() ? EmiIngredient.of(ingredient) : EmiIngredient.of(stacks);
    }

    private static boolean isSlimeBlock(ItemStack stack) {
        if (stack.is(Items.SLIME_BLOCK) || stack.is(SlimeItemTags.SLIME_BLOCKS)) return true;
        return stack.getItem() instanceof BlockItem blockItem && SlimeBlocks.SLIME_BLOCKS.containsValue(blockItem.getBlock());
    }
}
