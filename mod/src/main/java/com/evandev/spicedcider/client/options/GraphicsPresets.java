package com.evandev.spicedcider.client.options;

import com.evandev.spicedcider.compat.lambdynlights.DynamicLightsSetting;
import com.evandev.spicedcider.compat.polytone.GodraysSettings;
import com.evandev.spicedcider.compat.sodium.SodiumSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.neoforged.fml.ModList;

public final class GraphicsPresets {
    private static final int FAST_RENDER_DISTANCE = 6;

    public static void applyFast() {
        Options options = Minecraft.getInstance().options;
        if (SettingsScreen.useSodium()) {
            SodiumSetting.set("voxy:enabled", false);
            if (!SodiumSetting.set("sodium:general.render_distance", FAST_RENDER_DISTANCE)) {
                options.renderDistance().set(FAST_RENDER_DISTANCE);
            }
            SodiumSetting.apply();
        } else {
            options.renderDistance().set(FAST_RENDER_DISTANCE);
        }
        options.save();
        if (ModList.get().isLoaded("lambdynlights")) DynamicLightsSetting.setMode("FAST");
        if (ModList.get().isLoaded("polytone")) GodraysSettings.setEnabled(false);
    }
}
