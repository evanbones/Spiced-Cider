package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.registry.ModTags;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PickaxeItem.class)
public class PickaxeItemMattockMixin {

    @ModifyReturnValue(method = "canPerformAction", at = @At("RETURN"))
    private boolean spicedcider$mattockDigsLikeShovel(boolean original, ItemStack stack, ItemAbility ability) {
        return original || ItemAbilities.DEFAULT_SHOVEL_ACTIONS.contains(ability) && stack.is(ModTags.Items.MATTOCKS);
    }
}
