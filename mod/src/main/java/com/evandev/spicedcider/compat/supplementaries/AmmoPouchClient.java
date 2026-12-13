package com.evandev.spicedcider.compat.supplementaries;

import com.evandev.spicedcider.content.item.musket.MusketItem;
import com.evandev.spicedcider.registry.ModItems;
import net.mehvahdjukaar.supplementaries.client.hud.SelectableContainerItemHud;
import net.mehvahdjukaar.supplementaries.client.renderers.items.SelectableItemOverlayRenderer;
import net.mehvahdjukaar.supplementaries.client.tooltip.SelectableContainerTooltip;
import net.mehvahdjukaar.supplementaries.common.utils.SlotReference;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

public class AmmoPouchClient {
    private static boolean pouchOpen;

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, AmmoPouchClient::onKey);
    }

    public static void registerTooltip(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(AmmoPouchContent.class, SelectableContainerTooltip::new);
    }

    public static void registerDecorations(RegisterItemDecorationsEvent event) {
        SelectableItemOverlayRenderer overlay = new SelectableItemOverlayRenderer();
        event.register(ModItems.AMMO_POUCH.get(), (graphics, font, stack, x, y) -> overlay.render(graphics, font, stack, x, y));
    }

    private static void onKey(InputEvent.Key event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.screen != null || !ClientRegistry.QUIVER_KEYBIND.matches(event.getKey(), event.getScanCode())) return;
        if (event.getAction() == GLFW.GLFW_RELEASE) {
            if (pouchOpen) SelectableContainerItemHud.getInstance().setUsingKeybind(SlotReference.EMPTY, player);
            pouchOpen = false;
            return;
        }
        if (!(player.getMainHandItem().getItem() instanceof MusketItem)) return;
        SlotReference pouch = AmmoPouches.find(player, false);
        if (pouch.isEmpty()) return;
        SelectableContainerItemHud.getInstance().setUsingKeybind(pouch, player);
        pouchOpen = true;
    }
}
