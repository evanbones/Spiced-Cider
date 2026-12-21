package com.evandev.spicedcider.compat.jei;

import com.evandev.spicedcider.compat.TanningRackDisplay;
import com.evandev.spicedcider.recipe.DryingRecipe;
import com.evandev.spicedcider.registry.ModBlocks;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.Arrays;

import static com.evandev.spicedcider.compat.TanningRackDisplay.AGENT_Y;
import static com.evandev.spicedcider.compat.TanningRackDisplay.HEIGHT;
import static com.evandev.spicedcider.compat.TanningRackDisplay.INPUT_X;
import static com.evandev.spicedcider.compat.TanningRackDisplay.INPUT_Y;
import static com.evandev.spicedcider.compat.TanningRackDisplay.LANG;
import static com.evandev.spicedcider.compat.TanningRackDisplay.OUTPUT_X;
import static com.evandev.spicedcider.compat.TanningRackDisplay.OUTPUT_Y;
import static com.evandev.spicedcider.compat.TanningRackDisplay.RACK_WIDTH;
import static com.evandev.spicedcider.compat.TanningRackDisplay.RACK_X;
import static com.evandev.spicedcider.compat.TanningRackDisplay.RACK_Y;
import static com.evandev.spicedcider.compat.TanningRackDisplay.WIDTH;

public class DryingRecipeJEICategory implements IRecipeCategory<RecipeHolder<DryingRecipe>> {
    private final IDrawable icon;
    private final IDrawable slot;
    private final ItemStack rack;

    public DryingRecipeJEICategory(IGuiHelper guiHelper) {
        this.rack = new ItemStack(ModBlocks.TANNING_RACK.get());
        this.icon = guiHelper.createDrawableItemStack(rack);
        this.slot = guiHelper.getSlotDrawable();
    }

    @Override
    public RecipeType<RecipeHolder<DryingRecipe>> getRecipeType() {
        return SpicedCiderJEIPlugin.DRYING;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("emi.category.spicedcider.tanning");
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<DryingRecipe> holder, IFocusGroup focuses) {
        DryingRecipe recipe = holder.value();
        builder.addSlot(RecipeIngredientRole.INPUT, INPUT_X, inputY(recipe))
                .setBackground(slot, -1, -1)
                .addItemStacks(Arrays.stream(recipe.ingredient().getItems())
                        .map(stack -> stack.copyWithCount(recipe.count()))
                        .toList());
        recipe.agent().ifPresent(agent ->
                builder.addSlot(recipe.consume() ? RecipeIngredientRole.INPUT : RecipeIngredientRole.CATALYST, INPUT_X, AGENT_Y)
                        .setBackground(slot, -1, -1)
                        .addIngredients(agent)
                        .addRichTooltipCallback((view, tooltip) -> {
                            if (recipe.consume()) {
                                tooltip.add(Component.translatable(LANG + ".agent.consumed").withStyle(ChatFormatting.RED));
                            } else {
                                view.getDisplayedIngredient(VanillaTypes.ITEM_STACK)
                                        .filter(ItemStack::isDamageableItem)
                                        .ifPresent(stack -> tooltip.add(Component.translatable(LANG + ".agent.damage", recipe.damage()).withStyle(ChatFormatting.GOLD)));
                            }
                        }));
        builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X, OUTPUT_Y)
                .setBackground(slot, -1, -1)
                .addItemStack(recipe.result().copy());
    }

    @Override
    public void draw(RecipeHolder<DryingRecipe> holder, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        DryingRecipe recipe = holder.value();
        TanningRackDisplay.drawRack(graphics, rack, RACK_X, RACK_Y);
        TanningRackDisplay.drawArrow(graphics, 40, inputY(recipe) + 7, 55);
        if (recipe.agent().isPresent()) TanningRackDisplay.drawArrow(graphics, 40, AGENT_Y + 7, 55);
        TanningRackDisplay.drawArrow(graphics, 119, OUTPUT_Y + 7, 136);
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, RecipeHolder<DryingRecipe> holder, IRecipeSlotsView slots, double mouseX, double mouseY) {
        if (mouseX >= RACK_X && mouseX < RACK_X + RACK_WIDTH && mouseY >= RACK_Y && mouseY < HEIGHT) {
            tooltip.add(TanningRackDisplay.timeTooltip(holder.value().time()));
        }
    }

    private static int inputY(DryingRecipe recipe) {
        return recipe.agent().isPresent() ? INPUT_Y : OUTPUT_Y;
    }
}
