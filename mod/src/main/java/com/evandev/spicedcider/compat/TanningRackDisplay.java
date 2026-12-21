package com.evandev.spicedcider.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

public class TanningRackDisplay {
    public static final int WIDTH = 176;
    public static final int HEIGHT = 88;
    public static final int INPUT_X = 18;
    public static final int INPUT_Y = 21;
    public static final int AGENT_Y = 53;
    public static final int OUTPUT_X = 142;
    public static final int OUTPUT_Y = 37;
    public static final int RACK_WIDTH = 62;
    public static final int RACK_X = WIDTH / 2 - RACK_WIDTH / 2;
    public static final int RACK_Y = 4;
    public static final String LANG = "emi.spicedcider.tanning";

    private static final float RACK_SCALE = 3.5F;
    private static final int ARROW_COLOR = 0xFF929292;

    public static void drawRack(GuiGraphics graphics, ItemStack rack, int x, int y) {
        int centerX = x + RACK_WIDTH / 2;
        drawEllipse(graphics, centerX, y + 63, 21, 5, 0x18000000);
        drawEllipse(graphics, centerX, y + 63, 17, 4, 0x24000000);
        drawEllipse(graphics, centerX, y + 63, 12, 2, 0x20000000);

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(centerX, y + 32, 0);
        pose.scale(RACK_SCALE, RACK_SCALE, 1.0F);
        graphics.renderFakeItem(rack, -8, -8);
        pose.popPose();
    }

    public static void drawArrow(GuiGraphics graphics, int left, int y, int right) {
        graphics.fill(left, y, right - 3, y + 2, ARROW_COLOR);
        for (int i = 0; i < 4; i++) {
            graphics.fill(right - 4 + i, y - 3 + i, right - 3 + i, y + 5 - i, ARROW_COLOR);
        }
    }

    public static Component timeTooltip(int time) {
        if (time == 1) return Component.translatable(LANG + ".time.instant");
        String seconds = time % 20 == 0 ? String.valueOf(time / 20) : String.format(Locale.ROOT, "%.2f", time / 20.0F).replaceAll("0+$", "");
        return Component.translatable(LANG + ".time", seconds);
    }

    private static void drawEllipse(GuiGraphics graphics, int x, int y, int radiusX, int radiusY, int color) {
        for (int dy = -radiusY; dy <= radiusY; dy++) {
            double relativeY = (double) dy / radiusY;
            int halfWidth = (int) Math.round(radiusX * Math.sqrt(1.0 - relativeY * relativeY));
            graphics.fill(x - halfWidth, y + dy, x + halfWidth + 1, y + dy + 1, color);
        }
    }
}
