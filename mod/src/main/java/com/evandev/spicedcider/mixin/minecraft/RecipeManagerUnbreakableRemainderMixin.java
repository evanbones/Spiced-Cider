package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.util.UnbreakableRemainders;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RecipeManager.class)
public class RecipeManagerUnbreakableRemainderMixin {

    @ModifyReturnValue(method = "getRemainingItemsFor", at = @At("RETURN"))
    private NonNullList<ItemStack> spicedcider$keepUnbreakableTools(NonNullList<ItemStack> remaining, RecipeType<?> type, RecipeInput input, Level level) {
        return UnbreakableRemainders.restore(input, remaining, level);
    }
}
