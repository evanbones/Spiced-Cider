package com.evandev.spicedcider.client;

import com.evandev.spicedcider.registry.ModDataComponents;
import com.mojang.serialization.Codec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.MapDecorations;

import java.util.Map;
import java.util.WeakHashMap;

public final class MapIconProperty {
    private static final float PLAIN = 0.0F;
    private static final float UNKNOWN = 1.0F;
    private static final ResourceLocation CUSTOM_DECORATIONS = ResourceLocation.fromNamespaceAndPath("moonlight", "custom_map_decorations");
    private static final Map<ResourceLocation, Float> ICONS = Map.ofEntries(
            icon("minecraft:red_x", 2), icon("minecraft:monument", 3), icon("minecraft:mansion", 4), icon("minecraft:trial_chambers", 5),
            icon("minecraft:jungle_temple", 6), icon("minecraft:swamp_hut", 7), icon("minecraft:desert_pyramid", 8), icon("minecraft:ancient_city", 9),
            icon("supplementaries:ancient_city", 9), icon("minecraft:mineshaft", 10), icon("minecraft:ocean_ruin_warm", 11), icon("supplementaries:ocean_ruin", 11),
            icon("minecraft:abandoned_camp", 12), icon("minecraft:village_plains", 13), icon("minecraft:village_desert", 14), icon("minecraft:village_savanna", 15),
            icon("minecraft:village_snowy", 16), icon("minecraft:village_taiga", 17), icon("spicedcider:ruined_portal", 18));
    private static final Map<ResourceLocation, Float> STRUCTURES = Map.ofEntries(
            icon("minecraft:buried_treasure", 2), icon("minecraft:monument", 3), icon("minecraft:mansion", 4), icon("minecraft:trial_chambers", 5),
            icon("minecraft:jungle_pyramid", 6), icon("nova_structures:jungle_ruins", 6), icon("minecraft:swamp_hut", 7), icon("nova_structures:mangrove_witch_hut", 7),
            icon("minecraft:desert_pyramid", 8), icon("minecraft:ancient_city", 9), icon("minecraft:mineshaft", 10), icon("minecraft:mineshaft_mesa", 10),
            icon("minecraft:ocean_ruin_warm", 11), icon("minecraft:ocean_ruin_cold", 11), icon("nova_structures:piglin_camp", 12), icon("nova_structures:deepslate_camp", 12),
            icon("piglinproliferation:traveler_camp", 12), icon("piglinproliferation:traveler_soul_camp", 12), icon("piglinproliferation:traveler_camp_gathering", 12),
            icon("minecraft:village_plains", 13), icon("minecraft:village_desert", 14), icon("minecraft:village_savanna", 15), icon("minecraft:village_snowy", 16),
            icon("minecraft:village_taiga", 17), icon("infernalexp:heaven_portal", 18),
            icon("nova_structures:undead_crypt", 19), icon("nova_structures:creeping_crypt", 19), icon("explorify:mausoleum", 19),
            icon("nomansland:small_dungeon", 20), icon("caverns_and_chasms:forge", 20), icon("nova_structures:bunker", 21),
            icon("nova_structures:shrine_tower", 22), icon("explorify:desert_shrine", 22), icon("nomansland:forest_temple", 22),
            icon("explorify:ruins", 23), icon("nova_structures:ruin_town", 23), icon("nomansland:desert_ruin", 23), icon("nomansland:alchemist_ruins", 23),
            icon("minecraft:trail_ruins", 23), icon("nova_structures:conduit_ruin", 24), icon("nova_structures:underground_house", 25),
            icon("nomansland:creeper_monument", 26), icon("nomansland:sniffer_monument", 26), icon("nomansland:drowned_monument", 26),
            icon("nomansland:grand_menhir", 27), icon("nomansland:menhir", 27), icon("nomansland:lone_menhir", 27), icon("nomansland:meeting_point", 27),
            icon("nomansland:dream_meeting_point", 27), icon("nomansland:deep_well", 28), icon("nomansland:desert_well", 28), icon("minecraft:desert_well", 28),
            icon("nomansland:bell_sanctuary", 29), icon("autumnity:maple_hut", 30), icon("environmental:log_cabin", 30), icon("snowyspirit:gingerbread_house", 30),
            icon("minecraft:igloo", 31), icon("minecraft:shipwreck", 32), icon("minecraft:shipwreck_beached", 32), icon("minecraft:fortress", 33),
            icon("minecraft:bastion_remnant", 34), icon("nova_structures:nether_port", 35), icon("hearths:crimson_tower", 35), icon("hearths:warped_tower", 35),
            icon("hearths:netherrack_spiral", 35));
    private static final Map<String, Float> STRUCTURE_PREFIXES = Map.of(
            "minecraft:abandoned_camp_", 12F, "nova_structures:skeleton_camp_", 12F, "minecraft:ruined_portal", 18F, "nova_structures:well_", 28F);
    private static final Map<Object, Float> CUSTOM_CACHE = new WeakHashMap<>();

    public static float get(ItemStack stack, ClientLevel level, LivingEntity entity, int seed) {
        ResourceLocation structure = stack.get(ModDataComponents.MAP_STRUCTURE.get());
        if (structure != null) {
            Float icon = structureIcon(structure);
            if (icon != null) return icon;
        }
        boolean target = false;
        MapDecorations decorations = stack.get(DataComponents.MAP_DECORATIONS);
        if (decorations != null) {
            for (MapDecorations.Entry entry : decorations.decorations().values()) {
                target = true;
                Float icon = entry.type().unwrapKey().map(key -> ICONS.get(key.location())).orElse(null);
                if (icon != null) return icon;
            }
        }
        DataComponentType<?> customType = BuiltInRegistries.DATA_COMPONENT_TYPE.get(CUSTOM_DECORATIONS);
        Object custom = customType == null ? null : stack.get(customType);
        if (custom != null) {
            synchronized (CUSTOM_CACHE) {
                return CUSTOM_CACHE.computeIfAbsent(custom, value -> customIcon(customType, value));
            }
        }
        return target || stack.getComponentsPatch().get(DataComponents.MAP_COLOR) != null ? UNKNOWN : PLAIN;
    }

    @SuppressWarnings("unchecked")
    private static float customIcon(DataComponentType<?> type, Object value) {
        Codec<Object> codec = (Codec<Object>) type.codec();
        ClientLevel level = Minecraft.getInstance().level;
        if (codec == null || level == null) return UNKNOWN;
        Tag tag = codec.encodeStart(level.registryAccess().createSerializationContext(NbtOps.INSTANCE), value).result().orElse(null);
        if (!(tag instanceof CompoundTag markers)) return UNKNOWN;
        for (String key : markers.getAllKeys()) {
            ResourceLocation id = ResourceLocation.tryParse(markers.getCompound(key).getString("type"));
            Float icon = id == null ? null : ICONS.get(id);
            if (icon != null) return icon;
        }
        return UNKNOWN;
    }

    private static Float structureIcon(ResourceLocation structure) {
        Float icon = STRUCTURES.get(structure);
        if (icon != null) return icon;
        String id = structure.toString();
        for (Map.Entry<String, Float> prefix : STRUCTURE_PREFIXES.entrySet()) {
            if (id.startsWith(prefix.getKey())) return prefix.getValue();
        }
        return null;
    }

    private static Map.Entry<ResourceLocation, Float> icon(String id, int index) {
        return Map.entry(ResourceLocation.parse(id), (float) index);
    }
}
