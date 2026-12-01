package com.evandev.spicedcider.compat.modestmining;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.handler.StandardRecipeHandler;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class ForgeGridFill implements StandardRecipeHandler<AbstractContainerMenu> {

    public static final ForgeGridFill HANDLER = new ForgeGridFill();

    private static final int GRID_SLOTS = 9;
    private static final int FIRST_INVENTORY_SLOT = 11;
    private static final int INVENTORY_SLOTS = 36;

    @Override
    public List<Slot> getInputSources(AbstractContainerMenu menu) {
        List<Slot> slots = new ArrayList<>(INVENTORY_SLOTS);
        for (int i = FIRST_INVENTORY_SLOT; i < FIRST_INVENTORY_SLOT + INVENTORY_SLOTS; i++) {
            slots.add(menu.getSlot(i));
        }
        return slots;
    }

    @Override
    public List<Slot> getCraftingSlots(AbstractContainerMenu menu) {
        List<Slot> slots = new ArrayList<>(GRID_SLOTS);
        for (int i = 0; i < GRID_SLOTS; i++) {
            slots.add(menu.getSlot(i));
        }
        return slots;
    }

    @Override
    public boolean supportsRecipe(EmiRecipe recipe) {
        return true;
    }

    public static EmiRecipe gridOnly(EmiRecipe recipe) {
        return recipe.getInputs().size() <= GRID_SLOTS ? recipe : new GridOnlyRecipe(recipe);
    }

    private record GridOnlyRecipe(EmiRecipe recipe) implements EmiRecipe {

        @Override
        public EmiRecipeCategory getCategory() {
            return recipe.getCategory();
        }

        @Override
        public @Nullable ResourceLocation getId() {
            return recipe.getId();
        }

        @Override
        public List<EmiIngredient> getInputs() {
            return recipe.getInputs().subList(0, GRID_SLOTS);
        }

        @Override
        public List<EmiIngredient> getCatalysts() {
            return recipe.getCatalysts();
        }

        @Override
        public List<EmiStack> getOutputs() {
            return recipe.getOutputs();
        }

        @Override
        public int getDisplayWidth() {
            return recipe.getDisplayWidth();
        }

        @Override
        public int getDisplayHeight() {
            return recipe.getDisplayHeight();
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            recipe.addWidgets(widgets);
        }

        @Override
        public boolean supportsRecipeTree() {
            return recipe.supportsRecipeTree();
        }

        @Override
        public boolean hideCraftable() {
            return recipe.hideCraftable();
        }

        @Override
        public @Nullable RecipeHolder<?> getBackingRecipe() {
            return recipe.getBackingRecipe();
        }
    }
}
