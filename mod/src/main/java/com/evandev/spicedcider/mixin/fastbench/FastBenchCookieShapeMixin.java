package com.evandev.spicedcider.mixin.fastbench;

import com.evandev.spicedcider.util.CookieShapes;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("fastbench")
@IfModLoaded("snowyspirit")
@Mixin(targets = "dev.shadowsoffire.fastbench.util.FastBenchUtil")
public class FastBenchCookieShapeMixin {

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/CraftingRecipe;assemble(Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack spicedcider$shapeFromGrid(CraftingRecipe recipe, RecipeInput input, HolderLookup.Provider registries, Operation<ItemStack> original) {
        return CookieShapes.shapeFromInput(original.call(recipe, input, registries), input);
    }
}
