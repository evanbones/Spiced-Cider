package com.evandev.spicedcider.client.options;

import com.evandev.spicedcider.client.options.setting.Setting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public final class PresetSetting implements Setting {
    private static final String CUSTOM = "custom";
    private static final long REFRESH_MS = 250L;

    private final SettingsScreen screen;
    private long lastCheck;

    public PresetSetting(SettingsScreen screen) {
        this.screen = screen;
    }

    private static Object detect() {
        GraphicsPresets.Preset preset = GraphicsPresets.current();
        return preset == null ? CUSTOM : preset;
    }

    private static Component label(Object value) {
        String key = value instanceof GraphicsPresets.Preset preset ? preset.key() : CUSTOM;
        return Component.translatable("spicedcider.options.preset." + key);
    }

    @Override
    public Component name() {
        return Component.translatable("spicedcider.options.preset");
    }

    @Override
    public List<FormattedCharSequence> tooltip() {
        return Minecraft.getInstance().font.split(Component.translatable("spicedcider.options.preset.tooltip"), 200);
    }

    @Override
    public boolean isDefault() {
        return GraphicsPresets.current() == GraphicsPresets.Preset.HIGH;
    }

    @Override
    public boolean canReset() {
        return true;
    }

    @Override
    public void reset() {
        GraphicsPresets.apply(GraphicsPresets.Preset.HIGH);
        screen.rebuildEntries();
    }

    @Override
    public AbstractWidget createWidget(int width) {
        return Button.builder(label(detect()), button -> {
            GraphicsPresets.Preset current = GraphicsPresets.current();
            GraphicsPresets.Preset[] presets = GraphicsPresets.Preset.values();
            int step = Screen.hasShiftDown() ? presets.length - 1 : 1;
            GraphicsPresets.Preset next = current == null
                    ? (step == 1 ? presets[0] : presets[presets.length - 1])
                    : presets[(current.ordinal() + step) % presets.length];
            GraphicsPresets.apply(next);
            screen.rebuildEntries();
        }).bounds(0, 0, width, 20).build();
    }

    @Override
    public void beforeRender(AbstractWidget widget) {
        long now = Util.getMillis();
        if (now - lastCheck < REFRESH_MS) return;
        lastCheck = now;
        widget.setMessage(label(detect()));
    }
}
