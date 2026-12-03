package com.evandev.spicedcider.mixin.valhelsia;

import com.evandev.spicedcider.util.BrokenItemUtil;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.stal111.valhelsia_structures.common.recipe.ToolCraftingRecipe;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("valhelsia_structures")
@Mixin(ToolCraftingRecipe.class)
public class ToolCraftingBrokenToolMixin {

    @ModifyReturnValue(method = "matches(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/world/level/Level;)Z", at = @At("RETURN"))
    private boolean spicedcider$rejectBrokenTools(boolean matches, CraftingInput input) {
        if (!matches) return false;
        for (int i = 0; i < input.size(); i++) {
            if (BrokenItemUtil.isBroken(input.getItem(i))) return false;
        }
        return true;
    }

    @ModifyReturnValue(method = "getRemainingItems(Lnet/minecraft/world/item/crafting/CraftingInput;)Lnet/minecraft/core/NonNullList;", at = @At("RETURN"))
    private NonNullList<ItemStack> spicedcider$keepBrokenTools(NonNullList<ItemStack> remaining, CraftingInput input) {
        for (int i = 0; i < remaining.size(); i++) {
            ItemStack tool = input.getItem(i);
            if (remaining.get(i).isEmpty() && tool.isDamageableItem() && BrokenItemUtil.isKeeper(tool)) {
                ItemStack broken = tool.copy();
                broken.setDamageValue(broken.getMaxDamage());
                remaining.set(i, broken);
            }
        }
        return remaining;
    }
}
