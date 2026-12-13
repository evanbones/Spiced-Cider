package com.evandev.spicedcider.compat.curios;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

public class CurioSlotHandler implements IItemHandlerModifiable {
    private final Player player;
    private final String identifier;

    public CurioSlotHandler(Player player, String identifier) {
        this.player = player;
        this.identifier = identifier;
    }

    private IDynamicStackHandler stacks() {
        return CuriosBridge.stacks(this.player, this.identifier);
    }

    @Override
    public int getSlots() {
        IDynamicStackHandler stacks = this.stacks();
        return stacks == null ? 0 : stacks.getSlots();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        IDynamicStackHandler stacks = this.stacks();
        return stacks == null || slot >= stacks.getSlots() ? ItemStack.EMPTY : stacks.getStackInSlot(slot);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        IDynamicStackHandler stacks = this.stacks();
        if (stacks != null && slot < stacks.getSlots()) stacks.setStackInSlot(slot, stack);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        IDynamicStackHandler stacks = this.stacks();
        return stacks == null || slot >= stacks.getSlots() ? stack : stacks.insertItem(slot, stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        IDynamicStackHandler stacks = this.stacks();
        return stacks == null || slot >= stacks.getSlots() ? ItemStack.EMPTY : stacks.extractItem(slot, amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        IDynamicStackHandler stacks = this.stacks();
        return stacks == null || slot >= stacks.getSlots() ? 0 : stacks.getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        IDynamicStackHandler stacks = this.stacks();
        return stacks != null && slot < stacks.getSlots() && stacks.isItemValid(slot, stack);
    }
}
