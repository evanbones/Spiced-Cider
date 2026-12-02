package com.evandev.spicedcider.compat.emi;

import com.stal111.valhelsia_structures.common.recipe.ToolCraftingRecipe;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.Arrays;
import java.util.List;

public final class ToolCraftingEmiRecipes {

    public static void register(EmiRegistry registry) {
        for (RecipeHolder<CraftingRecipe> holder : registry.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            if (!(holder.value() instanceof ToolCraftingRecipe recipe)) continue;
            if (recipe.result().isEmpty() || recipe.tool().isEmpty() || recipe.ingredient().isEmpty()) continue;
            registry.addRecipe(new EmiCraftingRecipe(List.of(tool(recipe.tool()), EmiIngredient.of(recipe.ingredient())),
                    EmiStack.of(recipe.result().copy()), holder.id(), true));
        }
    }

    private static EmiIngredient tool(Ingredient tool) {
        return EmiIngredient.of(Arrays.stream(tool.getItems()).map(stack -> {
            EmiStack emiStack = EmiStack.of(stack);
            if (stack.isDamageableItem()) {
                ItemStack used = stack.copy();
                used.setDamageValue(used.getDamageValue() + 1);
                emiStack.setRemainder(EmiStack.of(used));
            }
            return emiStack;
        }).toList());
    }
}
