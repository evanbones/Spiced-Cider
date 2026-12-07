package com.evandev.spicedcider.compat.supplementaries;

import net.mehvahdjukaar.supplementaries.common.items.SelectableContainerItem;
import net.mehvahdjukaar.supplementaries.common.network.ServerBoundCycleSelectableContainerItemPacket;
import net.mehvahdjukaar.supplementaries.common.utils.SlotReference;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

public class SelectableContainerScrolling {

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, SelectableContainerScrolling::onScroll);
    }

    private static void onScroll(ScreenEvent.MouseScrolled.Pre event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen) || event.getScrollDeltaY() == 0) return;
        Slot slot = screen.getSlotUnderMouse();
        if (slot == null || !screen.getMenu().getCarried().isEmpty()) return;
        if (!(slot.getItem().getItem() instanceof SelectableContainerItem<?, ?>)) return;
        if (slot.container instanceof Inventory) {
            PacketDistributor.sendToServer(new ServerBoundCycleSelectableContainerItemPacket(event.getScrollDeltaY() > 0 ? -1 : 1, SlotReference.inv(slot.getContainerSlot())));
        }
        event.setCanceled(true);
    }
}
