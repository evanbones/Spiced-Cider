package com.evandev.spicedcider.mixin.reliablebackpacks;

import com.evandev.spicedcider.compat.reliablebackpacks.WornBackpackSlots;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("reliable_backpacks")
@Mixin(AbstractContainerMenu.class)
public abstract class WorkstationMenuBackpackMixin {

    @WrapOperation(method = "doClick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;quickMoveStack(Lnet/minecraft/world/entity/player/Player;I)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack spicedcider$quickMoveWithBackpack(AbstractContainerMenu menu, Player player, int index, Operation<ItemStack> original) {
        if (!WornBackpackSlots.hasWorkstationRows(menu)) return original.call(menu, player, index);
        return WornBackpackSlots.quickMoveWorkstation(menu, player, index, slot -> original.call(menu, player, slot));
    }
}
