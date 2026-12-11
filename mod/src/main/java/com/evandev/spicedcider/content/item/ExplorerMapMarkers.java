package com.evandev.spicedcider.content.item;

import net.mehvahdjukaar.moonlight.api.map.MapDataRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.Map;

public class ExplorerMapMarkers {
    private static final ResourceLocation TARGET_X = ResourceLocation.withDefaultNamespace("target_x");
    private static final ResourceLocation GENERIC = ResourceLocation.fromNamespaceAndPath("moonlight", "generic_structure");
    private static final ResourceLocation CAMP = ResourceLocation.withDefaultNamespace("abandoned_camp");
    private static final Map<String, String> VANILLA = Map.ofEntries(
            Map.entry("minecraft:swamp_hut", "minecraft:swamp_hut"), Map.entry("nova_structures:mangrove_witch_hut", "minecraft:swamp_hut"),
            Map.entry("minecraft:desert_pyramid", "minecraft:desert_pyramid"), Map.entry("minecraft:jungle_pyramid", "minecraft:jungle_temple"),
            Map.entry("nova_structures:jungle_ruins", "minecraft:jungle_temple"), Map.entry("minecraft:monument", "minecraft:monument"),
            Map.entry("minecraft:mansion", "minecraft:mansion"), Map.entry("minecraft:trial_chambers", "minecraft:trial_chambers"),
            Map.entry("minecraft:village_plains", "minecraft:village_plains"), Map.entry("minecraft:village_desert", "minecraft:village_desert"),
            Map.entry("minecraft:village_savanna", "minecraft:village_savanna"), Map.entry("minecraft:village_snowy", "minecraft:village_snowy"),
            Map.entry("minecraft:village_taiga", "minecraft:village_taiga"), Map.entry("infernalexp:heaven_portal", "spicedcider:ruined_portal"));
    private static final String[] CAMPS = {"minecraft:abandoned_camp_", "nova_structures:skeleton_camp_", "nova_structures:piglin_camp",
            "nova_structures:deepslate_camp", "piglinproliferation:traveler_"};

    public static ResourceLocation forStructure(ServerLevel level, Holder<Structure> structure, ResourceLocation requested) {
        if (requested != null && !requested.equals(TARGET_X)) return requested;
        if (structure.unwrapKey().isEmpty()) return requested;
        if (!MapDataRegistry.getDecorationFoStructure(level, structure).is(GENERIC)) return null;
        String id = structure.unwrapKey().get().location().toString();
        ResourceLocation vanilla = vanilla(id);
        return vanilla != null && BuiltInRegistries.MAP_DECORATION_TYPE.containsKey(vanilla) ? vanilla : requested;
    }

    private static ResourceLocation vanilla(String id) {
        String mapped = VANILLA.get(id);
        if (mapped != null) return ResourceLocation.parse(mapped);
        for (String camp : CAMPS) {
            if (id.startsWith(camp)) return CAMP;
        }
        return null;
    }
}
