package com.evandev.spicedcider.weather.client;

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

public record CloudHeightSetting(ModConfigSpec.IntValue value) implements Setting {

    public static Entry entry() {
        return new SettingEntry(new CloudHeightSetting(SpicedCiderConfig.CLIENT.cloudHeightOffset));
    }

    @Override
    public Component name() {
        return Component.translatable("spicedcider.options.cloud_height");
    }

    @Override
    public List<FormattedCharSequence> tooltip() {
        return Minecraft.getInstance().font.split(Component.translatable("spicedcider.options.cloud_height.tooltip"), 200);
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
        value.save();
    }

    @Override
    public boolean isActive() {
        return true;
    }

    @Override
    public AbstractWidget createWidget(int width) {
        return new StepSlider(width, -64, 128, 8, value.get(),
                offset -> Component.translatable("spicedcider.options.value.blocks", offset > 0 ? "+" + offset : String.valueOf(offset)),
                value::set,
                value::save);
    }
}
