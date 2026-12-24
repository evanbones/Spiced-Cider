package com.evandev.spicedcider.compat.personality;

import com.evandev.spicedcider.client.options.PackDefaults;
import com.evandev.spicedcider.client.options.entry.Entry;
import com.evandev.spicedcider.client.options.entry.SettingEntry;
import com.evandev.spicedcider.client.options.setting.CycleSetting;
import com.teamabnormals.personality.core.other.PersonalityKeyBindings;
import net.minecraft.network.chat.Component;

import java.util.List;

public class PersonalitySettings {

    public static Entry toggleCrawl() {
        return new SettingEntry(new CycleSetting<>(Component.translatable("key.personality.crawl"),
                () -> List.of(true, false),
                PersonalityKeyBindings.TOGGLE_CRAWL::get,
                PersonalityKeyBindings.TOGGLE_CRAWL::set,
                toggle -> Component.translatable(toggle ? "options.key.toggle" : "options.key.hold"))
                .defaultValue(PackDefaults.raw("personalityToggleCrawl").map(Boolean::valueOf).orElse(false)));
    }
}
