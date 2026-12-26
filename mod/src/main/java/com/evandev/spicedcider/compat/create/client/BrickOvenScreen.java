package com.evandev.spicedcider.compat.create.client;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.create.oven.BrickOvenMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public class BrickOvenScreen extends AbstractContainerScreen<BrickOvenMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "textures/gui/container/brick_oven.png");
    private static final ResourceLocation FLAME_SPRITE = ResourceLocation.withDefaultNamespace("container/furnace/lit_progress");
    private static final ResourceLocation ARROW_SPRITE = ResourceLocation.withDefaultNamespace("container/furnace/burn_progress");
    private static final int FLAME_X = 81;
    private static final int FLAME_Y = 50;
    private static final int FLAME = 14;
    private static final int ARROW_X = 76;
    private static final int ARROW_Y = 28;
    private static final int ARROW_W = 24;
    private static final int ARROW_H = 16;

    public BrickOvenScreen(BrickOvenMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int spots = Math.max(1, menu.heatSpots());
        int flame = menu.heated() == 0 ? 0 : Math.max(3, FLAME * menu.heated() / spots);
        if (flame > 0) graphics.blitSprite(FLAME_SPRITE, FLAME, FLAME, 0, FLAME - flame, leftPos + FLAME_X, topPos + FLAME_Y + FLAME - flame, FLAME, flame);
        int arrow = Mth.ceil(ARROW_W * menu.progress());
        if (arrow > 0) graphics.blitSprite(ARROW_SPRITE, ARROW_W, ARROW_H, 0, 0, leftPos + ARROW_X, topPos + ARROW_Y, arrow, ARROW_H);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        if (isHovering(FLAME_X, FLAME_Y, FLAME, FLAME, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("spicedcider.brick_oven.heated", menu.heated(), menu.heatSpots()), mouseX, mouseY);
        } else if (isHovering(ARROW_X, ARROW_Y, ARROW_W, ARROW_H, mouseX, mouseY)) {
            graphics.renderComponentTooltip(font, List.of(Component.translatable("spicedcider.brick_oven.batch", menu.maxCrafts())), mouseX, mouseY);
        }
    }
}
