package com.evandev.spicedcider.compat.modulation;

import com.evandev.modulation.config.ModConfig;
import com.evandev.modulation.modules.vanilla.VanillaBugfixesModule;
import com.evandev.spicedcider.client.options.entry.Entry;
import com.evandev.spicedcider.client.options.entry.SettingEntry;
import com.evandev.spicedcider.client.options.setting.CycleSetting;
import net.minecraft.network.chat.Component;

public final class ImprovedFogSettings {

    public static Entry improvedFog() {
        return new SettingEntry(CycleSetting.toggle(Component.translatable("spicedcider.options.improved_fog"), ImprovedFogSettings::enabled, ImprovedFogSettings::setEnabled)
                .defaultValue(false)
                .tooltip(Component.translatable("spicedcider.options.improved_fog.tooltip")));
    }

    private static boolean enabled() {
        return VanillaBugfixesModule.IMPROVED_FOG.on();
    }

    private static void setEnabled(boolean enabled) {
        VanillaBugfixesModule.IMPROVED_FOG.setValue(enabled);
        VanillaBugfixesModule.IMPROVED_FOG.onApply();
        ModConfig.save();
    }
}
