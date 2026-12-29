package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.compat.curios.CuriosCompat;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityWornTotemMixin {

    @WrapOperation(method = "checkTotemDeathProtection", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack spicedcider$wornOrCoolingTotem(LivingEntity entity, InteractionHand hand, Operation<ItemStack> original) {
        ItemStack held = original.call(entity, hand);
        if (entity instanceof Player player && player.getCooldowns().isOnCooldown(Items.TOTEM_OF_UNDYING)) {
            return held.is(Items.TOTEM_OF_UNDYING) ? ItemStack.EMPTY : held;
        }
        if (hand != InteractionHand.OFF_HAND || held.is(Items.TOTEM_OF_UNDYING)) return held;
        ItemStack worn = CuriosCompat.findEquipped(entity, stack -> stack.is(Items.TOTEM_OF_UNDYING));
        return worn.isEmpty() ? held : worn;
    }
}
