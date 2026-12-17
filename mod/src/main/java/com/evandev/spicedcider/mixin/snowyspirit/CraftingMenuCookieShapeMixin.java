package com.evandev.spicedcider.mixin.snowyspirit;

import com.evandev.spicedcider.util.CookieShapes;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("snowyspirit")
@Mixin(CraftingMenu.class)
public class CraftingMenuCookieShapeMixin {

    @WrapOperation(method = "slotChangedCraftingGrid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/CraftingRecipe;assemble(Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack spicedcider$shapeFromGrid(CraftingRecipe recipe, RecipeInput input, HolderLookup.Provider registries, Operation<ItemStack> original) {
        return CookieShapes.shapeFromInput(original.call(recipe, input, registries), input);
    }
}
