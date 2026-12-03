package com.evandev.spicedcider.mixin.nomansland;

import com.evandev.spicedcider.registry.ModAttachments;
import com.farcr.nomansland.common.block.pots.PotBlock;
import com.farcr.nomansland.common.blockentity.PotBlockEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("nomansland")
@Mixin(PotBlock.class)
public class PotBlockBreakMixin {

    @WrapOperation(method = "hasSilkTouch(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getEnchantmentLevel(Lnet/minecraft/core/Holder;)I"))
    private static int spicedcider$silkTouchCountsBakedEnchantments(ItemStack tool, Holder<Enchantment> enchantment, Operation<Integer> original) {
        return Math.max(original.call(tool, enchantment), EnchantmentHelper.getItemEnchantmentLevel(enchantment, tool));
    }

    @WrapOperation(method = "getExpDrop", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getEnchantmentLevel(Lnet/minecraft/core/Holder;)I"))
    private int spicedcider$expSilkTouchCountsBakedEnchantments(ItemStack tool, Holder<Enchantment> enchantment, Operation<Integer> original) {
        return Math.max(original.call(tool, enchantment), EnchantmentHelper.getItemEnchantmentLevel(enchantment, tool));
    }

    @WrapOperation(method = "onRemove", at = @At(value = "FIELD", target = "Lcom/farcr/nomansland/common/blockentity/PotBlockEntity;preventRegen:Z", opcode = Opcodes.GETFIELD))
    private boolean spicedcider$placedPotsDoNotRegenerate(PotBlockEntity pot, Operation<Boolean> original) {
        return original.call(pot) || pot.getData(ModAttachments.PLAYER_PLACED_POT);
    }
}
