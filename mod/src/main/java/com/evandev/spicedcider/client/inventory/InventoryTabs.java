package com.evandev.spicedcider.client.inventory;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.util.List;
import java.util.function.Function;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class InventoryTabs {
    private static final ResourceLocation FIELD_GUIDE = ResourceLocation.fromNamespaceAndPath("fieldguide", "field_guide");
    private static final ResourceLocation ATLAS = ResourceLocation.fromNamespaceAndPath("map_atlases", "atlas");
    private static final ResourceLocation GLOBE = ResourceLocation.fromNamespaceAndPath("supplementaries", "globe");
    private static boolean returnToInventory;
    private static boolean awaitingScreen;

    public static boolean enabled() {
        return SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.inventoryTabs, false);
    }

    public static List<Tab> tabs() {
        return List.of(
                new Tab("inventory", Component.translatable("container.inventory"), player -> new ItemStack(Items.CHEST), null),
                new Tab("advancements", Component.translatable("gui.advancements"), player -> advancementsIcon(), InventoryTabs::openAdvancements),
                new Tab("field_guide", Component.translatable("item.fieldguide.field_guide"), player -> CarriedItems.find(player, FIELD_GUIDE, false), InventoryTabs::openFieldGuide),
                new Tab("map_atlas", Component.translatable("item.map_atlases.atlas"), InventoryTabs::atlasIcon, InventoryTabs::openAtlas));
    }

    private static ItemStack atlasIcon(LocalPlayer player) {
        if (!ModList.get().isLoaded("map_atlases")) return ItemStack.EMPTY;
        ItemStack atlas = CarriedItems.find(player, ATLAS, true);
        return atlas.isEmpty() || !AtlasTabOpener.hasMaps(atlas) ? ItemStack.EMPTY : atlas;
    }

    private static ItemStack advancementsIcon() {
        return BuiltInRegistries.ITEM.getOptional(GLOBE).map(ItemStack::new).orElseGet(() -> new ItemStack(Items.WRITABLE_BOOK));
    }

    @SubscribeEvent
    public static void onInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof InventoryScreen screen) || !enabled()) return;
        List<Tab> tabs = tabs();
        for (Tab tab : tabs) {
            event.addListener(new InventoryTabButton(screen, tab, tabs));
        }
    }

    @SubscribeEvent
    public static void onOpening(ScreenEvent.Opening event) {
        if (event.getNewScreen() instanceof InventoryScreen) returnToInventory = false;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!returnToInventory) return;
        if (minecraft.player == null) {
            returnToInventory = false;
            return;
        }
        if (minecraft.screen != null) {
            awaitingScreen = false;
            return;
        }
        if (awaitingScreen) return;
        returnToInventory = false;
        minecraft.setScreen(new InventoryScreen(minecraft.player));
    }

    static void open(Runnable opener) {
        returnToInventory = true;
        awaitingScreen = true;
        opener.run();
    }

    private static void openAdvancements(LocalPlayer player, ItemStack icon) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.setScreen(new AdvancementsScreen(player.connection.getAdvancements(), minecraft.screen));
    }

    private static void openFieldGuide(LocalPlayer player, ItemStack icon) {
        if (!ModList.get().isLoaded("fieldguide")) return;
        try {
            Class.forName("com.evandev.fieldguide.client.FieldGuideClient").getMethod("openDefaultScreen").invoke(null);
        } catch (ReflectiveOperationException e) {
            SpicedCider.LOGGER.warn("Could not open the Field Guide from the inventory tab", e);
        }
    }

    private static void openAtlas(LocalPlayer player, ItemStack atlas) {
        if (ModList.get().isLoaded("map_atlases")) AtlasTabOpener.open(atlas);
    }

    public interface Opener {
        void open(LocalPlayer player, ItemStack icon);
    }

    public record Tab(String id, Component name, Function<LocalPlayer, ItemStack> icon, Opener opener) {
        public boolean isInventory() {
            return this.opener == null;
        }
    }
}
