package com.evandev.spicedcider.client.render;

import com.evandev.spicedcider.client.options.entry.Entry;
import com.evandev.spicedcider.client.options.entry.SettingEntry;
import com.evandev.spicedcider.client.options.setting.Setting;
import com.evandev.spicedcider.client.options.setting.StepSlider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public record RenderScaleSetting(ModConfigSpec.IntValue value) implements Setting {

    public static Entry entry() {
        return new SettingEntry(new RenderScaleSetting(SpicedCiderConfig.CLIENT.renderScale));
    }

    @Override
    public Component name() {
        return Component.translatable("spicedcider.options.render_scale");
    }

    @Override
    public List<FormattedCharSequence> tooltip() {
        return Minecraft.getInstance().font.split(Component.translatable("spicedcider.options.render_scale.tooltip"), 200);
    }

    @Override
    public boolean isDefault() {
        return value.get().equals(value.getDefault());
    }

    @Override
    public boolean canReset() {
        return true;
    }

    @Override
    public void reset() {
        value.set(value.getDefault());
        save();
    }

    @Override
    public AbstractWidget createWidget(int width) {
        return new StepSlider(width, 50, 200, 25, value.get(),
                percent -> Component.translatable("spicedcider.options.value.percent", percent),
                value::set,
                this::save);
    }

    private void save() {
        value.save();
        if (value.get() == 100) {
            Minecraft.getInstance().execute(RenderScale::release);
        }
    }
}
