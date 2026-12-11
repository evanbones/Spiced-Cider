package com.evandev.spicedcider.compat.emi;

import com.evandev.spicedcider.networking.LootDisplayPayload.Drop;
import com.evandev.spicedcider.registry.ModItems;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;

import java.util.List;

public class PanningEmiRecipe extends LootEmiRecipe {
    public static final int COLUMNS = 5;
    private static final int SCENE_X = 20;
    private static final int SCENE_W = 48;
    private static final int SCENE_H = 50;

    public PanningEmiRecipe(EmiRecipeCategory category, ResourceLocation id, List<Drop> drops) {
        super(category, id, List.of(EmiIngredient.of(List.of(EmiStack.of(Fluids.WATER)))), drops, SCENE_X + SCENE_W + 4, 0, COLUMNS, SCENE_H);
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        int height = getDisplayHeight();
        widgets.addSlot(inputs.getFirst(), 0, (height - SLOT) / 2)
                .appendTooltip(Component.translatable("emi.spicedcider.panning.water").withStyle(ChatFormatting.GREEN));
        widgets.addDrawable(SCENE_X, (height - SCENE_H) / 2, SCENE_W, SCENE_H, (graphics, mouseX, mouseY, delta) -> drawScene(graphics));
        addOutputs(widgets);
    }

    private void drawScene(GuiGraphics graphics) {
        long time = EmiScenes.millis();
        float swish = Mth.sin(time / 1000f * Mth.TWO_PI * 1.5f);
        EmiScenes.beginIso(graphics, SCENE_W / 2f, SCENE_H / 2f + 6, 18);
        EmiScenes.block(graphics, Blocks.GRAVEL.defaultBlockState(), 0, -1, 0);
        EmiScenes.fluid(graphics, Fluids.WATER, 0, 0.875f);
        EmiScenes.itemFlat(graphics, new ItemStack(ModItems.COPPER_PAN.get()), 0.5f + swish * 0.08f, 1.25f + Math.abs(swish) * 0.04f, 0.5f, 0.8f, swish * 22f);
        EmiScenes.endIso(graphics);
    }
}
