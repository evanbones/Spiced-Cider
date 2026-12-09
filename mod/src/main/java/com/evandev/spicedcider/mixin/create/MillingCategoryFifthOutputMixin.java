package com.evandev.spicedcider.mixin.create;

import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@IfModLoaded("create")
@Mixin(targets = "com.simibubi.create.compat.jei.category.MillingCategory", remap = false)
public class MillingCategoryFifthOutputMixin {
    private static final String SET_RECIPE = "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lcom/simibubi/create/content/kinetics/crusher/AbstractCrushingRecipe;Lmezz/jei/api/recipe/IFocusGroup;)V";
    private static final String ADD_SLOT = "Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;addSlot(Lmezz/jei/api/recipe/RecipeIngredientRole;II)Lmezz/jei/api/gui/builder/IRecipeSlotBuilder;";

    @ModifyArg(method = SET_RECIPE, at = @At(value = "INVOKE", target = ADD_SLOT, ordinal = 1), index = 1)
    private int spicedcider$fifthOutputX(int x, @Local(ordinal = 0) int index) {
        return index == 4 ? 114 : x;
    }

    @ModifyArg(method = SET_RECIPE, at = @At(value = "INVOKE", target = ADD_SLOT, ordinal = 1), index = 2)
    private int spicedcider$fifthOutputY(int y, @Local(ordinal = 0) int index) {
        return index == 4 ? 8 : y;
    }
}
