package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

import java.util.Map;
import java.util.regex.Pattern;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class ItemRarityEvents {
    private static final Map<String, Rarity> RARITIES = Map.ofEntries(
            Map.entry("caverns_and_chasms:monocle", Rarity.UNCOMMON),
            Map.entry("caverns_and_chasms:unicorn_horn", Rarity.UNCOMMON),
            Map.entry("caverns_and_chasms:lost_goat_horn", Rarity.UNCOMMON),
            Map.entry("minecraft:goat_horn", Rarity.UNCOMMON),
            Map.entry("minecraft:echo_shard", Rarity.UNCOMMON),
            Map.entry("minecraft:recovery_compass", Rarity.UNCOMMON),
            Map.entry("minecraft:trial_key", Rarity.UNCOMMON),
            Map.entry("minecraft:ominous_trial_key", Rarity.UNCOMMON),
            Map.entry("minecraft:netherite_scrap", Rarity.UNCOMMON),
            Map.entry("minecraft:ancient_debris", Rarity.UNCOMMON),
            Map.entry("minecraft:trident", Rarity.RARE),
            Map.entry("minecraft:silence_armor_trim_smithing_template", Rarity.EPIC),
            Map.entry("bountifulfares:solid_ceramic", Rarity.COMMON),
            Map.entry("supplementaries:globe", Rarity.COMMON),
            Map.entry("supplementaries:globe_sepia", Rarity.COMMON),
            Map.entry("supplementaries:quiver", Rarity.COMMON),
            Map.entry("vista:mirror", Rarity.COMMON),
            Map.entry("vista:cassette", Rarity.COMMON),
            Map.entry("vista:hollow_cassette", Rarity.COMMON),
            Map.entry("vista:burned_cassette", Rarity.COMMON)
    );
    private static final Pattern ENDGAME_GEAR = Pattern.compile("[a-z0-9_.-]+:(netherite|necromium|prismarite|valkyrium)_(sword|shovel|pickaxe|axe|hoe|spear|knife|hammer|lance"
            + "|fishing_rod|shield|helmet|chestplate|leggings|boots|diving_helmet|diving_boots|backtank|(horse|nautilus|wolf)_armor)");
    private static final Pattern ENDGAME_MATERIAL = Pattern.compile("[a-z0-9_.-]+:(netherite|necromium|prismarite|valkyrium)_(ingot|ingot_placed|nugget|block|sheet|hook)");
    private static final Pattern LOOT_ONLY = Pattern.compile("[a-z0-9_.-]+:([a-z0-9_]+_armor_trim_smithing_template|smithing_template_rune|[a-z0-9_]+_pottery_sherd|disc_fragment_[a-z0-9_]+|enchantment_tablet(_[a-z0-9_]+)?)");
    private static final Pattern HOGLIN_FOOD = Pattern.compile("mynethersdelight:(hoglin_hide|roast_ear|(raw|roast)_stuffed_hoglin|plate_of_stuffed_hoglin(_[a-z]+)?)");
    private static final Pattern MUSIC_DISC = Pattern.compile("[a-z0-9_.-]+:music_disc_[a-z0-9_]+");

    @SubscribeEvent
    public static void setRarities(ModifyDefaultComponentsEvent event) {
        for (Item item : BuiltInRegistries.ITEM) {
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            Rarity rarity = rarity(id);
            if (rarity != null) event.modify(item, builder -> builder.set(DataComponents.RARITY, rarity));
        }
    }

    private static Rarity rarity(String id) {
        Rarity rarity = RARITIES.get(id);
        if (rarity != null) return rarity;
        if (ENDGAME_GEAR.matcher(id).matches() || MUSIC_DISC.matcher(id).matches()) return Rarity.RARE;
        if (ENDGAME_MATERIAL.matcher(id).matches() || LOOT_ONLY.matcher(id).matches()) return Rarity.UNCOMMON;
        return HOGLIN_FOOD.matcher(id).matches() ? Rarity.COMMON : null;
    }
}
