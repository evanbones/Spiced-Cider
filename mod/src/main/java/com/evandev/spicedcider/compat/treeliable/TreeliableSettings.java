package com.evandev.spicedcider.compat.treeliable;

import com.evandev.spicedcider.client.options.entry.Entry;
import com.evandev.spicedcider.client.options.entry.SettingEntry;
import com.evandev.spicedcider.client.options.setting.CycleSetting;
import com.evandev.treeliable.client.Client;
import com.evandev.treeliable.common.config.ModConfig;
import net.minecraft.network.chat.Component;

public class TreeliableSettings {

    public static Entry fellOnlyWhileSneaking() {
        return new SettingEntry(CycleSetting.toggle(Component.translatable("option.spicedcider.fellOnlyWhileSneaking"),
                () -> !ModConfig.get().choppingEnabled, enabled -> {
                    ModConfig.get().choppingEnabled = !enabled;
                    ModConfig.save();
                    Client.getChopSettings().setChoppingEnabled(!enabled);
                }).defaultValue(false).tooltip(Component.translatable("option.spicedcider.fellOnlyWhileSneaking.tooltip")));
    }
}
