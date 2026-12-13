package com.evandev.spicedcider.compat.curios;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class CuriosBridge {

    public static ItemStack findEquipped(LivingEntity entity, Predicate<ItemStack> predicate) {
        for (ItemStack stack : equipped(entity)) {
            if (predicate.test(stack)) return stack;
        }
        return ItemStack.EMPTY;
    }

    public static List<ItemStack> equipped(LivingEntity entity) {
        List<ItemStack> result = new ArrayList<>();
        CuriosApi.getCuriosInventory(entity).ifPresent(inventory -> {
            for (ICurioStacksHandler handler : inventory.getCurios().values()) {
                IDynamicStackHandler stacks = handler.getStacks();
                for (int i = 0; i < stacks.getSlots(); i++) {
                    ItemStack stack = stacks.getStackInSlot(i);
                    if (!stack.isEmpty()) result.add(stack);
                }
            }
        });
        return result;
    }

    public static CurioLocation locate(LivingEntity entity, Predicate<ItemStack> predicate) {
        return CuriosApi.getCuriosInventory(entity).map(inventory -> {
            for (var entry : inventory.getCurios().entrySet()) {
                IDynamicStackHandler stacks = entry.getValue().getStacks();
                for (int i = 0; i < stacks.getSlots(); i++) {
                    ItemStack stack = stacks.getStackInSlot(i);
                    if (!stack.isEmpty() && predicate.test(stack)) return new CurioLocation(entry.getKey(), i, stack);
                }
            }
            return null;
        }).orElse(null);
    }

    public static ItemStack stackIn(LivingEntity entity, String identifier, int index) {
        IDynamicStackHandler stacks = stacks(entity, identifier);
        return stacks == null || index >= stacks.getSlots() ? ItemStack.EMPTY : stacks.getStackInSlot(index);
    }

    public static IDynamicStackHandler stacks(LivingEntity entity, String identifier) {
        return CuriosApi.getCuriosInventory(entity)
                .flatMap(inventory -> inventory.getStacksHandler(identifier))
                .map(ICurioStacksHandler::getStacks)
                .orElse(null);
    }
}
