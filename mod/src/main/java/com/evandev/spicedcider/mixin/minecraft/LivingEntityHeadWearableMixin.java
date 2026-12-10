package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.registry.ModTags;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LivingEntity.class)
public class LivingEntityHeadWearableMixin {
    @WrapMethod(method = "getEquipmentSlotForItem")
    private EquipmentSlot spicedcider$wearOnHead(ItemStack stack, Operation<EquipmentSlot> original) {
        if (stack.is(ModTags.Items.HEAD_WEARABLE)) return EquipmentSlot.HEAD;
        return original.call(stack);
    }
}
