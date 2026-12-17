package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.util.UnbreakableRemainders;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.block.CrafterBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CrafterBlock.class)
public class CrafterUnbreakableRemainderMixin {

    @ModifyExpressionValue(method = "dispenseFrom", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/CraftingRecipe;getRemainingItems(Lnet/minecraft/world/item/crafting/RecipeInput;)Lnet/minecraft/core/NonNullList;"))
    private NonNullList<ItemStack> spicedcider$keepUnbreakableTools(NonNullList<ItemStack> remaining, BlockState state, ServerLevel level, BlockPos pos, @Local CraftingInput input) {
        return UnbreakableRemainders.restore(input, remaining, level);
    }
}
