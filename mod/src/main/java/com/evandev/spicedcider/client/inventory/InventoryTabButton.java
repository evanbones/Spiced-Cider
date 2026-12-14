package com.evandev.spicedcider.client.inventory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class InventoryTabButton extends AbstractButton {
    public static final int TOP_ROOM = 28;
    private static final int TOP_WIDTH = 26;
    private static final int TOP_HEIGHT = 32;
    private static final int SIDE_WIDTH = 32;
    private static final int SIDE_HEIGHT = 28;

    private final InventoryScreen screen;
    private final InventoryTabs.Tab tab;
    private final List<InventoryTabs.Tab> tabs;
    private ItemStack icon = ItemStack.EMPTY;
    private boolean top;
    private int index;
    private int updatedTick = -1;

    public InventoryTabButton(InventoryScreen screen, InventoryTabs.Tab tab, List<InventoryTabs.Tab> tabs) {
        super(0, 0, TOP_WIDTH, TOP_ROOM, tab.name());
        this.screen = screen;
        this.tab = tab;
        this.tabs = tabs;
        this.update();
    }

    private void update() {
        LocalPlayer player = Minecraft.getInstance().player;
        int tick = player == null ? -1 : player.tickCount;
        if (tick == this.updatedTick && tick >= 0) {
            this.place();
            return;
        }
        this.updatedTick = tick;
        ItemStack found = player == null ? ItemStack.EMPTY : this.tab.icon().apply(player);
        if (!ItemStack.isSameItemSameComponents(found, this.icon)) this.icon = found.copyWithCount(1);
        this.active = !this.icon.isEmpty();
        this.index = 0;
        for (InventoryTabs.Tab other : this.tabs) {
            if (other == this.tab) break;
            if (player != null && !other.icon().apply(player).isEmpty()) this.index++;
        }
        this.place();
    }

    private void place() {
        this.top = this.screen.getGuiTop() >= TOP_ROOM;
        if (this.top) {
            this.setRectangle(TOP_WIDTH, TOP_ROOM, this.screen.getGuiLeft() + this.index * (TOP_WIDTH + 1), this.screen.getGuiTop() - TOP_ROOM);
        } else {
            this.setRectangle(SIDE_WIDTH - 4, SIDE_HEIGHT, this.screen.getGuiLeft() + this.screen.getXSize(), this.screen.getGuiTop() + this.index * SIDE_HEIGHT);
        }
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.update();
        if (!this.active) return;
        if (this.isHovered()) this.screen.setTooltipForNextRenderPass(this.tab.name());
        boolean selected = this.tab.isInventory();
        int x = this.getX();
        int y = this.getY();
        if (this.top) {
            int column = Math.min(this.index, 6) + 1;
            if (selected) {
                graphics.blitSprite(ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_selected_" + column), x, y, TOP_WIDTH, TOP_HEIGHT);
            } else {
                graphics.blitSprite(ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_unselected_" + column), TOP_WIDTH, TOP_HEIGHT, 0, 0, x, y, TOP_WIDTH, TOP_ROOM);
            }
            graphics.renderItem(this.icon, x + 5, y + 9);
        } else {
            String part = this.index == 0 ? "top" : "middle";
            if (selected) {
                graphics.blitSprite(ResourceLocation.withDefaultNamespace("advancements/tab_right_" + part + "_selected"), x - 4, y, SIDE_WIDTH, SIDE_HEIGHT);
            } else {
                graphics.blitSprite(ResourceLocation.withDefaultNamespace("advancements/tab_right_" + part), SIDE_WIDTH, SIDE_HEIGHT, 4, 0, x, y, SIDE_WIDTH - 4, SIDE_HEIGHT);
            }
            graphics.renderItem(this.icon, x + 2, y + 5);
        }
    }

    @Override
    public void onPress() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || this.tab.isInventory()) return;
        ItemStack stack = this.tab.icon().apply(player);
        if (stack.isEmpty()) return;
        InventoryTabs.open(() -> this.tab.opener().open(player, stack));
    }

    @Override
    protected void updateWidgetNarration(@NotNull NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
