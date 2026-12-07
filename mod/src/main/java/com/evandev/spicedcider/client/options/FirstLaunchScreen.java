package com.evandev.spicedcider.client.options;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FirstLaunchScreen extends Screen {
    private static final int TEXT_WIDTH = 320;
    private static final int BUTTON_WIDTH = 76;
    private static final int GAP = 6;

    private final Screen parent;
    private MultiLineLabel intro = MultiLineLabel.EMPTY;
    private MultiLineLabel footer = MultiLineLabel.EMPTY;
    private int introTop;
    private int buttonsTop;

    public FirstLaunchScreen(Screen parent) {
        super(Component.translatable("spicedcider.first_launch.title"));
        this.parent = parent;
    }

    public static boolean shouldShow() {
        Path marker = marker();
        if (Files.exists(marker)) return false;
        if (hasWorlds()) {
            markDone();
            return false;
        }
        return true;
    }

    private static Path marker() {
        return FMLPaths.GAMEDIR.get().resolve(SpicedCider.MOD_ID).resolve("first_launch_done");
    }

    private static boolean hasWorlds() {
        Path saves = FMLPaths.GAMEDIR.get().resolve("saves");
        if (!Files.isDirectory(saves)) return false;
        try (var worlds = Files.list(saves)) {
            return worlds.anyMatch(Files::isDirectory);
        } catch (IOException e) {
            return false;
        }
    }

    private static void markDone() {
        Path marker = marker();
        try {
            Files.createDirectories(marker.getParent());
            Files.writeString(marker, "");
        } catch (IOException e) {
            SpicedCider.LOGGER.warn("Could not save first launch marker", e);
        }
    }

    @Override
    protected void init() {
        intro = MultiLineLabel.create(font, Component.translatable("spicedcider.first_launch.intro"), TEXT_WIDTH);
        footer = MultiLineLabel.create(font, Component.translatable("spicedcider.first_launch.footer"), TEXT_WIDTH);
        int lineHeight = font.lineHeight + 2;
        int contentHeight = 20 + intro.getLineCount() * lineHeight + 16 + lineHeight + 6 + 20 + 12 + footer.getLineCount() * lineHeight;
        int top = Math.max(10, (height - contentHeight) / 2);
        introTop = top + 20;
        buttonsTop = introTop + intro.getLineCount() * lineHeight + 16 + lineHeight + 6;

        GraphicsPresets.Preset[] presets = GraphicsPresets.Preset.values();
        int left = width / 2 - (presets.length * BUTTON_WIDTH + (presets.length - 1) * GAP) / 2;
        for (int i = 0; i < presets.length; i++) {
            GraphicsPresets.Preset preset = presets[i];
            addRenderableWidget(Button.builder(Component.translatable("spicedcider.options.preset." + preset.key()), button -> choose(preset))
                    .bounds(left + i * (BUTTON_WIDTH + GAP), buttonsTop, BUTTON_WIDTH, 20)
                    .tooltip(Tooltip.create(Component.translatable("spicedcider.options.preset." + preset.key() + ".tooltip")))
                    .build());
        }
    }

    private void choose(GraphicsPresets.Preset preset) {
        if (GraphicsPresets.current() != preset) GraphicsPresets.apply(preset);
        markDone();
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int lineHeight = font.lineHeight + 2;
        graphics.drawCenteredString(font, title, width / 2, introTop - 20, 0xFFFFFF);
        intro.renderCentered(graphics, width / 2, introTop, lineHeight, 0xD0D0D0);
        graphics.drawCenteredString(font, Component.translatable("spicedcider.first_launch.preset"), width / 2, buttonsTop - lineHeight - 6, 0xFFFFFF);
        footer.renderCentered(graphics, width / 2, buttonsTop + 32, lineHeight, 0xA0A0A0);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
