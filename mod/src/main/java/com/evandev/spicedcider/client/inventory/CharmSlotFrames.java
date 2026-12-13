package com.evandev.spicedcider.client.inventory;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.curios.CuriosCompat;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class CharmSlotFrames {
    static final ResourceLocation INVENTORY = ResourceLocation.withDefaultNamespace("textures/gui/container/inventory.png");

    @SubscribeEvent
    public static void onRenderBackground(ContainerScreenEvent.Render.Background event) {
        if (event.getContainerScreen() instanceof InventoryScreen screen && CuriosCompat.isLoaded()) {
            CharmSlotFrameRenderer.render(screen, event.getGuiGraphics());
        }
    }
}
