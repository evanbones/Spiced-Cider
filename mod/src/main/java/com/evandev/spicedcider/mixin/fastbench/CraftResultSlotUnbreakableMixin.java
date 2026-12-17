package com.evandev.spicedcider.mixin.fastbench;

import com.evandev.spicedcider.util.UnbreakableRemainders;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("fastbench")
@Mixin(targets = "dev.shadowsoffire.fastbench.util.CraftResultSlotExt")
public class CraftResultSlotUnbreakableMixin {

    @WrapOperation(method = "onTake", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/CraftingRecipe;getRemainingItems(Lnet/minecraft/world/item/crafting/RecipeInput;)Lnet/minecraft/core/NonNullList;"))
    private NonNullList<ItemStack> spicedcider$keepUnbreakableTools(CraftingRecipe recipe, RecipeInput input, Operation<NonNullList<ItemStack>> original, Player player, ItemStack taken) {
        return UnbreakableRemainders.restore(input, original.call(recipe, input), player.level());
    }
}
