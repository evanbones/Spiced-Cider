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
    private static final Map<String, Rarity> RARITIES = Map.of(
            "caverns_and_chasms:monocle", Rarity.UNCOMMON,
            "caverns_and_chasms:unicorn_horn", Rarity.UNCOMMON,
            "minecraft:trident", Rarity.RARE
    );
    private static final Pattern ENDGAME_GEAR = Pattern.compile("[a-z0-9_.-]+:(netherite|necromium|prismarite|valkyrium)_(sword|shovel|pickaxe|axe|hoe|spear|knife|hammer|lance"
            + "|fishing_rod|shield|helmet|chestplate|leggings|boots|diving_helmet|diving_boots|backtank|(horse|nautilus|wolf)_armor)");

    @SubscribeEvent
    public static void setRarities(ModifyDefaultComponentsEvent event) {
        for (Item item : BuiltInRegistries.ITEM) {
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            Rarity rarity = ENDGAME_GEAR.matcher(id).matches() ? Rarity.RARE : RARITIES.get(id);
            if (rarity != null) event.modify(item, builder -> builder.set(DataComponents.RARITY, rarity));
        }
    }
}
