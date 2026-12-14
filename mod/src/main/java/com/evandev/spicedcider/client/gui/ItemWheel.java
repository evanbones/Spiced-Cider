package com.evandev.spicedcider.client.gui;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public final class ItemWheel {
    private static final float MAX_RADIUS = 72.0F;
    private static final float LABEL_MARGIN = 3.0F;
    private static final float[] LABEL_SCALES = {WheelLabel.SCALE, 0.625F, 0.5F};
    private static final int[] LABEL_WRAPS = {Integer.MAX_VALUE, 96, 72, 56};
    private static final float DEADZONE = 8.0F;
    private static final float MOUSE_SCALE = 0.2F;
    private static final float OPEN_MILLIS = 250.0F;
    private static final ResourceLocation CURSOR = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "textures/gui/shape_wheel/cursor.png");
    private static final int CURSOR_SIZE = 16;

    @Nullable
    private Object owner;
    private int count;
    private float cursorX;
    private float cursorY;
    private long openedAt;
    private float layoutRadius = -1.0F;
    private float labelScale;
    private int labelWrap;
    private boolean cursorVisible;

    public static boolean enabled() {
        return SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.itemWheels, false);
    }

    public record Entry(Consumer<GuiGraphics> icon, Component name) {
    }

    public void open(Object owner, int count) {
        if (owner == this.owner && count == this.count) return;
        this.owner = owner;
        this.count = count;
        this.cursorX = 0.0F;
        this.cursorY = 0.0F;
        this.openedAt = Util.getMillis();
        this.layoutRadius = -1.0F;
        this.cursorVisible = false;
    }

    public void close() {
        this.owner = null;
    }

    public boolean isOpen() {
        return this.owner != null;
    }

    public int turn(double dx, double dy) {
        if (dx != 0.0 || dy != 0.0) this.cursorVisible = true;
        return this.moveCursor(this.cursorX + (float) dx * MOUSE_SCALE, this.cursorY + (float) dy * MOUSE_SCALE);
    }

    public int stick(double x, double y) {
        double length = Math.sqrt(x * x + y * y);
        if (length <= 1.0E-3) return -1;
        this.cursorVisible = false;
        float radius = this.radius();
        return this.moveCursor((float) (x / length) * radius, (float) (y / length) * radius);
    }

    public static int pointed(float x, float y, int count) {
        if (count <= 0 || x * x + y * y < DEADZONE * DEADZONE) return -1;
        return WheelButtons.sector(x, y, count);
    }

    private int moveCursor(float x, float y) {
        float radius = this.radius();
        float length = Mth.sqrt(x * x + y * y);
        if (length > radius) {
            x *= radius / length;
            y *= radius / length;
        }
        this.cursorX = x;
        this.cursorY = y;
        return pointed(x, y, this.count);
    }

    private float radius() {
        return this.layoutRadius > 0.0F ? this.layoutRadius : WheelButtons.ringRadius(this.count);
    }

    private void layout(List<Entry> entries, Font font) {
        float ring = WheelButtons.ringRadius(entries.size());
        float buttonReach = WheelButtons.SIZE / 2.0F + LABEL_MARGIN;
        float best = Float.MAX_VALUE;
        for (float target : LABEL_SCALES) {
            float scale = WheelLabel.snap(target);
            for (int wrap : LABEL_WRAPS) {
                float needed = 0.0F;
                for (Entry entry : entries) {
                    List<FormattedCharSequence> lines = font.split(entry.name(), wrap);
                    if (lines.size() > WheelLabel.MAX_LINES) {
                        needed = -1.0F;
                        break;
                    }
                    needed = Math.max(needed, WheelLabel.reach(font, lines, scale));
                }
                if (needed < 0.0F) continue;
                float radius = Math.max(ring, needed + buttonReach);
                if (radius <= MAX_RADIUS) {
                    this.layoutRadius = radius;
                    this.labelScale = scale;
                    this.labelWrap = wrap;
                    return;
                }
                if (radius < best) {
                    best = radius;
                    this.layoutRadius = Math.min(radius, MAX_RADIUS);
                    this.labelScale = scale;
                    this.labelWrap = wrap;
                }
            }
        }
        if (this.layoutRadius < 0.0F) {
            this.layoutRadius = ring;
            this.labelScale = WheelLabel.snap(WheelLabel.SCALE);
            this.labelWrap = 96;
        }
    }

    public void render(GuiGraphics graphics, List<Entry> entries, int selected, @Nullable Component idleLabel, boolean showCursor) {
        if (entries.isEmpty() && idleLabel == null) return;
        Font font = Minecraft.getInstance().font;
        if (this.layoutRadius < 0.0F) this.layout(entries, font);
        float progress = Mth.clamp((Util.getMillis() - this.openedAt) / OPEN_MILLIS, 0.0F, 1.0F);
        float ease = 1.0F - (1.0F - progress) * (1.0F - progress);
        float radius = this.layoutRadius * ease;
        float centreX = graphics.guiWidth() / 2.0F;
        float centreY = graphics.guiHeight() / 2.0F;

        RenderSystem.enableBlend();
        for (int index = 0; index < entries.size(); index++) {
            WheelButtons.render(graphics, entries.get(index).icon(), index, entries.size(), radius, centreX, centreY, index == selected);
        }
        Component label = selected >= 0 && selected < entries.size() ? entries.get(selected).name() : idleLabel;
        if (label != null) {
            List<FormattedCharSequence> lines = WheelLabel.split(font, label, this.labelWrap);
            WheelLabel.render(graphics, font, lines, centreX, centreY, progress < 1.0F ? this.labelScale * ease : this.labelScale);
        }
        if (showCursor && this.cursorVisible) {
            graphics.pose().pushPose();
            graphics.pose().translate(centreX + this.cursorX, centreY + this.cursorY, 400.0F);
            graphics.blit(CURSOR, 0, 0, 0.0F, 0.0F, CURSOR_SIZE, CURSOR_SIZE, CURSOR_SIZE, CURSOR_SIZE);
            graphics.pose().popPose();
        }
        graphics.flush();
        RenderSystem.disableBlend();
    }
}
