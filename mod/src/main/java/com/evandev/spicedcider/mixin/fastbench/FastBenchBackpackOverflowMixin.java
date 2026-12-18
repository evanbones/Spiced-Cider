package com.evandev.spicedcider.mixin.fastbench;

import com.evandev.spicedcider.compat.reliablebackpacks.WornBackpackContainer;
import com.evandev.spicedcider.compat.reliablebackpacks.WornBackpackSlots;
import com.evandev.spicedcider.mixin.reliablebackpacks.AbstractContainerMenuAccessor;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.shadowsoffire.fastbench.util.CraftingInventoryExt;
import dev.shadowsoffire.fastbench.util.FastBenchUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("fastbench")
@IfModLoaded("reliable_backpacks")
@Mixin(value = FastBenchUtil.class, remap = false)
public class FastBenchBackpackOverflowMixin {

    @WrapMethod(method = "handleShiftCraft(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/inventory/AbstractContainerMenu;Lnet/minecraft/world/inventory/Slot;Ldev/shadowsoffire/fastbench/util/CraftingInventoryExt;Lnet/minecraft/world/inventory/ResultContainer;II)Lnet/minecraft/world/item/ItemStack;")
    private static ItemStack spicedcider$overflowIntoBackpack(Player player, AbstractContainerMenu menu, Slot slot, CraftingInventoryExt grid, ResultContainer result, int start, int end, Operation<ItemStack> original) {
        if (!WornBackpackSlots.isOpen(menu)) return original.call(player, menu, slot, grid, result, start, end);
        int first = WornBackpackSlots.first(menu);
        return FastBenchUtil.handleShiftCraft(player, menu, slot, grid, result, (m, stack) -> {
            AbstractContainerMenuAccessor mover = (AbstractContainerMenuAccessor) m;
            boolean moved = mover.spicedcider$moveItemStackTo(stack, start, end, true);
            if (!stack.isEmpty()) moved |= mover.spicedcider$moveItemStackTo(stack, first, first + WornBackpackContainer.SIZE, false);
            return !moved;
        });
    }
}
