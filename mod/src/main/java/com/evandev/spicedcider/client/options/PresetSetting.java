package com.evandev.spicedcider.client.options;

import com.evandev.spicedcider.client.options.setting.Setting;
import com.evandev.spicedcider.client.options.setting.StepSlider;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class PresetSetting implements Setting {
    private static final GraphicsPresets.Preset[] PRESETS = GraphicsPresets.Preset.values();
    private static final long REFRESH_MS = 250L;

    private final SettingsScreen screen;
    @Nullable
    private GraphicsPresets.Preset current;
    @Nullable
    private GraphicsPresets.Preset picked;
    private long lastCheck;

    public PresetSetting(SettingsScreen screen) {
        this.screen = screen;
        this.current = GraphicsPresets.current();
    }

    private Component label(int index) {
        GraphicsPresets.Preset shown = picked != null ? PRESETS[index] : current;
        return Component.translatable("spicedcider.options.preset." + (shown == null ? "custom" : shown.key()));
    }

    private void applyPicked() {
        GraphicsPresets.Preset preset = picked;
        picked = null;
        if (preset == null || preset == GraphicsPresets.current()) return;
        GraphicsPresets.apply(preset);
        screen.rebuildEntries();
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
        return current != null || picked != null;
    }

    @Override
    public boolean canReset() {
        return true;
    }

    @Override
    public void reset() {
        GraphicsPresets.apply(GraphicsPresets.basis());
        screen.rebuildEntries();
    }

    @Override
    public AbstractWidget createWidget(int width) {
        return new StepSlider(width, 0, PRESETS.length - 1, 1, GraphicsPresets.basis().ordinal(),
                this::label, index -> picked = PRESETS[index], this::applyPicked);
    }

    @Override
    public void beforeRender(AbstractWidget widget) {
        long now = Util.getMillis();
        if (picked != null || now - lastCheck < REFRESH_MS) return;
        lastCheck = now;
        current = GraphicsPresets.current();
        ((StepSlider) widget).moveTo(GraphicsPresets.basis().ordinal());
    }
}
