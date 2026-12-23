package com.evandev.spicedcider.client.inventory;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.NotNull;
import org.violetmoon.quark.content.management.client.screen.widgets.MiniInventoryButton;

public class RecipeBookMiniButton extends ImageButton {
    private static final Component TOOLTIP = Component.translatable("spicedcider.gui.recipe_book");
    private static final WidgetSprites SPRITES = new WidgetSprites(
            ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "inventory/recipe_book"),
            ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "inventory/recipe_book_highlighted"));
    private static final int SIZE = 10;
    private static final int SPACING = 12;
    private static final int RIGHTMOST_X = 158;
    private static final int ROW_Y = 71;
    private static final boolean QUARK = ModList.get().isLoaded("quark");

    private final InventoryScreen screen;

    public RecipeBookMiniButton(InventoryScreen screen, ImageButton original) {
        super(original.getX(), original.getY(), original.getWidth(), original.getHeight(), RecipeBookComponent.RECIPE_BUTTON_SPRITES, button -> original.onPress(), TOOLTIP);
        this.screen = screen;
    }

    public static boolean enabled() {
        return SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.moveRecipeBookButton, false);
    }

    public void place() {
        int x = this.screen.getGuiLeft() + RIGHTMOST_X;
        int y = this.screen.getGuiTop() + ROW_Y;
        if (QUARK) {
            for (GuiEventListener child : this.screen.children()) {
                if (!(child instanceof MiniInventoryButton button) || !button.visible) continue;
                x = Math.min(x, button.getX() - SPACING);
                y = button.getY();
            }
        }
        this.setRectangle(SIZE, SIZE, x, y);
    }

    @Override
    public void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blitSprite(SPRITES.get(this.isActive(), this.isHoveredOrFocused()), this.getX(), this.getY(), this.width, this.height);
        if (this.isHovered()) graphics.renderTooltip(Minecraft.getInstance().font, TOOLTIP, mouseX, mouseY);
    }
}
