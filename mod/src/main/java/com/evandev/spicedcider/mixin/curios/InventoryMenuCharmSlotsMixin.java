package com.evandev.spicedcider.mixin.curios;

import com.evandev.spicedcider.compat.curios.CharmSlot;
import com.evandev.spicedcider.compat.curios.CuriosCompat;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("curios")
@Mixin(value = InventoryMenu.class, priority = 1100)
public abstract class InventoryMenuCharmSlotsMixin extends RecipeBookMenu<CraftingInput, CraftingRecipe> {
    @Unique
    private int spicedcider$firstCharmSlot = -1;

    public InventoryMenuCharmSlotsMixin(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void spicedcider$addCharmSlots(Inventory playerInventory, boolean active, Player owner, CallbackInfo ci) {
        if ((Object) this.getClass() != InventoryMenu.class || !CuriosCompat.inventorySlotsEnabled()) return;
        this.spicedcider$firstCharmSlot = this.slots.size();
        for (CharmSlot.Layout layout : CharmSlot.LAYOUT) {
            this.addSlot(new CharmSlot(owner, layout));
        }
    }

    @WrapMethod(method = "quickMoveStack")
    private ItemStack spicedcider$quickMoveCharms(Player player, int index, Operation<ItemStack> original) {
        int first = this.spicedcider$firstCharmSlot;
        if (first < 0 || index == InventoryMenu.RESULT_SLOT) return original.call(player, index);
        int end = first + CharmSlot.LAYOUT.size();
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return original.call(player, index);
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index >= first && index < end) {
            if (!this.moveItemStackTo(stack, InventoryMenu.INV_SLOT_START, InventoryMenu.USE_ROW_SLOT_END, false)) return ItemStack.EMPTY;
        } else if (index >= InventoryMenu.INV_SLOT_START && index < InventoryMenu.USE_ROW_SLOT_END && this.spicedcider$fitsEmptyCharmSlot(stack, first, end)) {
            if (!this.moveItemStackTo(stack, first, end, false)) return original.call(player, index);
        } else {
            return original.call(player, index);
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY, copy);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return copy;
    }

    @Unique
    private boolean spicedcider$fitsEmptyCharmSlot(ItemStack stack, int first, int end) {
        for (int i = first; i < end; i++) {
            Slot charm = this.slots.get(i);
            if (charm.isActive() && !charm.hasItem() && charm.mayPlace(stack)) return true;
        }
        return false;
    }
}
