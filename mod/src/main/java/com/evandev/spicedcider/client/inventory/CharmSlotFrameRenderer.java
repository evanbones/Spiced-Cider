package com.evandev.spicedcider.client.inventory;

import com.evandev.spicedcider.compat.curios.CharmSlot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.Slot;

public class CharmSlotFrameRenderer {

    public static void render(InventoryScreen screen, GuiGraphics graphics) {
        for (Slot slot : screen.getMenu().slots) {
            if (slot instanceof CharmSlot && slot.isActive()) {
                graphics.blit(CharmSlotFrames.INVENTORY, screen.getGuiLeft() + slot.x - 1, screen.getGuiTop() + slot.y - 1, 76, 61, 18, 18);
            }
        }
    }
}
