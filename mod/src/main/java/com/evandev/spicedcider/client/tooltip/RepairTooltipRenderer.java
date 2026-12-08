package com.evandev.spicedcider.client.tooltip;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class RepairTooltipRenderer implements ClientTooltipComponent {
    private static final int ICON = 16;
    private static final int GAP = 6;
    private static final ItemStack GRINDSTONE = new ItemStack(Items.GRINDSTONE);

    private final RepairTooltip tooltip;
    private final Component label = Component.translatable("tooltip.spicedcider.repair_with").withStyle(ChatFormatting.DARK_GREEN);
    private final Component sharpen = Component.translatable("tooltip.spicedcider.sharpen_bonus").withStyle(ChatFormatting.GRAY);

    public RepairTooltipRenderer(RepairTooltip tooltip) {
        this.tooltip = tooltip;
    }

    @Override
    public int getHeight() {
        return ICON + 2;
    }

    @Override
    public int getWidth(@NotNull Font font) {
        int width = 0;
        if (!tooltip.materials().isEmpty()) width += font.width(label) + 2 + tooltip.materials().size() * (ICON + 1);
        if (tooltip.sharpenable()) width += (width > 0 ? GAP : 0) + ICON + 1 + font.width(sharpen);
        return width;
    }

    @Override
    public void renderImage(@NotNull Font font, int x, int y, @NotNull GuiGraphics graphics) {
        int textY = y + (ICON - font.lineHeight) / 2 + 2;
        int cursor = x;
        if (!tooltip.materials().isEmpty()) {
            graphics.drawString(font, label, cursor, textY, 0xFFFFFFFF);
            cursor += font.width(label) + 2;
            long tick = Util.getMillis() / 1000;
            for (List<ItemStack> group : tooltip.materials()) {
                graphics.renderItem(group.get((int) (tick % group.size())), cursor, y);
                cursor += ICON + 1;
            }
            cursor += GAP;
        }
        if (tooltip.sharpenable()) {
            graphics.renderItem(GRINDSTONE, cursor, y);
            graphics.drawString(font, sharpen, cursor + ICON + 1, textY, 0xFFFFFFFF);
        }
    }
}
