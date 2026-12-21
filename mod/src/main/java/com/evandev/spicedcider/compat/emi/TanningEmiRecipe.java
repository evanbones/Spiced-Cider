package com.evandev.spicedcider.compat.emi;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.TanningRackDisplay;
import com.evandev.spicedcider.recipe.DryingRecipe;
import com.evandev.spicedcider.registry.ModItems;
import com.evandev.spicedcider.registry.ModRecipeSerializers;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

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

public class TanningEmiRecipe extends BasicEmiRecipe {
    private final EmiIngredient hide;
    private final EmiIngredient agent;
    private final boolean hasAgent;
    private final boolean consume;
    private final int damage;
    private final int time;
    private final ItemStack rack;

    private TanningEmiRecipe(EmiRecipeCategory category, RecipeHolder<DryingRecipe> holder) {
        super(category, holder.id(), WIDTH, HEIGHT);
        DryingRecipe recipe = holder.value();
        this.hide = EmiIngredient.of(recipe.ingredient(), recipe.count());
        this.agent = recipe.agent().map(EmiIngredient::of).orElse(EmiStack.EMPTY);
        this.hasAgent = recipe.agent().isPresent();
        this.consume = recipe.consume();
        this.damage = recipe.damage();
        this.time = recipe.time();

        EmiStack rackStack = EmiStack.of(ModItems.TANNING_RACK.get());
        this.rack = rackStack.getItemStack();

        this.inputs = hasAgent && consume ? List.of(hide, agent) : List.of(hide);
        this.catalysts = hasAgent && !consume ? List.of(rackStack, agent) : List.of(rackStack);
        this.outputs = List.of(EmiStack.of(recipe.result().copy()));
    }

    public static void register(EmiRegistry registry) {
        EmiStack rack = EmiStack.of(ModItems.TANNING_RACK.get());
        EmiRecipeCategory category = new EmiRecipeCategory(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "tanning"), rack);
        registry.addCategory(category);
        registry.addWorkstation(category, rack);
        for (RecipeHolder<DryingRecipe> holder : registry.getRecipeManager().getAllRecipesFor(ModRecipeSerializers.DRYING_TYPE.get())) {
            registry.addRecipe(new TanningEmiRecipe(category, holder));
        }
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        int inputY = hasAgent ? INPUT_Y : OUTPUT_Y;
        widgets.addDrawable(RACK_X, RACK_Y, RACK_WIDTH, HEIGHT - RACK_Y,
                        (graphics, mouseX, mouseY, delta) -> TanningRackDisplay.drawRack(graphics, rack, 0, 0))
                .tooltipText(List.of(TanningRackDisplay.timeTooltip(time)));
        addArrow(widgets, 40, inputY + 7, 55);
        if (hasAgent) addArrow(widgets, 40, AGENT_Y + 7, 55);
        addArrow(widgets, 119, OUTPUT_Y + 7, 136);
        widgets.addSlot(hide, INPUT_X - 1, inputY - 1);
        if (hasAgent) addAgentTooltip(widgets.addSlot(agent, INPUT_X - 1, AGENT_Y - 1));
        widgets.addSlot(outputs.getFirst(), OUTPUT_X - 1, OUTPUT_Y - 1).recipeContext(this);
    }

    private void addAgentTooltip(SlotWidget slot) {
        if (consume) {
            slot.appendTooltip(Component.translatable(LANG + ".agent.consumed").withStyle(ChatFormatting.RED));
            return;
        }
        boolean anyDamageable = agent.getEmiStacks().stream().anyMatch(stack -> stack.getItemStack().isDamageableItem());
        if (anyDamageable) {
            slot.appendTooltip(Component.translatable(LANG + ".agent.damage", damage).withStyle(ChatFormatting.GOLD));
        }
    }

    private static void addArrow(WidgetHolder widgets, int left, int y, int right) {
        int width = right - left;
        widgets.addDrawable(left, y - 3, width, 8, (graphics, mouseX, mouseY, delta) -> TanningRackDisplay.drawArrow(graphics, 0, 3, width));
    }
}
