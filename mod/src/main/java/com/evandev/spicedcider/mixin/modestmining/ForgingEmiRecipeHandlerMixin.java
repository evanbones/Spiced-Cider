package com.evandev.spicedcider.mixin.modestmining;

import com.evandev.spicedcider.compat.modestmining.ForgeGridFill;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.handler.EmiCraftContext;
import dev.emi.emi.api.widget.Widget;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;

@IfModLoaded("modestmining")
@IfModLoaded("emi")
@Mixin(targets = "com.baisylia.modestmining.integration.emi.ForgingEmiRecipeHandler", remap = false)
public class ForgingEmiRecipeHandlerMixin {

    @SuppressWarnings({"rawtypes", "unchecked"})
    public boolean canCraft(EmiRecipe recipe, EmiCraftContext context) {
        return ForgeGridFill.HANDLER.canCraft(ForgeGridFill.gridOnly(recipe), context);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public boolean craft(EmiRecipe recipe, EmiCraftContext context) {
        return ForgeGridFill.HANDLER.craft(ForgeGridFill.gridOnly(recipe), context);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public void render(EmiRecipe recipe, EmiCraftContext context, List<Widget> widgets, GuiGraphics draw) {
        ForgeGridFill.HANDLER.render(ForgeGridFill.gridOnly(recipe), context, widgets, draw);
    }
}
