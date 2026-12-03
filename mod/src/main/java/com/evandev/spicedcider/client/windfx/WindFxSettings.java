package com.evandev.spicedcider.client.windfx;

import com.evandev.spicedcider.client.options.entry.Entry;
import com.evandev.spicedcider.client.options.entry.SettingEntry;
import com.evandev.spicedcider.client.options.setting.CycleSetting;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class WindFxSettings {

    public static Entry foliageSway() {
        ModConfigSpec.BooleanValue value = WindFx.config().foliageWind;
        return new SettingEntry(CycleSetting.toggle(Component.translatable("spicedcider.options.foliage_sway"), value::get, enabled -> {
            value.set(enabled);
            value.save();
        }).defaultValue(value.getDefault()).tooltip(Component.translatable("spicedcider.options.foliage_sway.tooltip")));
    }
}
