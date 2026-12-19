package com.evandev.spicedcider.content.vault;

import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.SlotItemHandler;

public class VaultSlot extends SlotItemHandler {
    private final VaultMenu menu;

    public VaultSlot(IItemHandler handler, VaultMenu menu, int index, int x, int y) {
        super(handler, index, x, y);
        this.menu = menu;
    }

    @Override
    public void setChanged() {
        if (getItemHandler() instanceof IItemHandlerModifiable modifiable) {
            modifiable.setStackInSlot(getSlotIndex(), getItem());
        }
    }

    @Override
    public boolean isActive() {
        int pos = this.menu.displayPos(getSlotIndex());
        if (pos < 0) return false;
        int visibleRow = pos / 9 - this.menu.scrollRow;
        return visibleRow >= 0 && visibleRow < VaultMenu.VISIBLE_ROWS;
    }
}
