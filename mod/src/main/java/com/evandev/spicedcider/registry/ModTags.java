package com.evandev.spicedcider.registry;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.entities.vehicle.VehicleKind;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.material.Fluid;

public class ModTags {
    public static class Items {
        public static final TagKey<Item> HAMMERS = tag("hammers");
        public static final TagKey<Item> MATTOCKS = tag("mattocks");
        public static final TagKey<Item> VEHICLE_CHESTS = tag("vehicle_chests");
        public static final TagKey<Item> UNPLACEABLE = tag("unplaceable");
        public static final TagKey<Item> CHARMS = ItemTags.create(ResourceLocation.fromNamespaceAndPath("curios", "charm"));
        public static final TagKey<Item> TICKS_IN_CHARM_SLOTS = tag("ticks_in_charm_slots");
        public static final TagKey<Item> HEAD_WEARABLE = tag("head_wearable");
        public static final TagKey<Item> GOLEM_HEADS = tag("golem_heads");
        public static final TagKey<Item> GRINDSTONE_SHARPENABLE = tag("grindstone_sharpenable");
        public static final TagKey<Item> GRINDSTONE_UNSHARPENABLE = tag("grindstone_unsharpenable");
        public static final TagKey<Item> UNIVERSAL_REPAIR_MATERIALS = tag("universal_repair_materials");
        public static final TagKey<Item> SLABFISH_RAVE_DISCS = tag("slabfish_rave_discs");
        public static final TagKey<Item> MUSKET_AMMO = tag("musket_ammo");
        public static final TagKey<Item> HANDCANNON_AMMO = tag("handcannon_ammo");
        public static final TagKey<Item> TIDAL_TOOLS = tag("tidal_tools");
        public static final TagKey<Item> TIDAL_ARMOR = tag("tidal_armor");
        public static final TagKey<Item> HAMMER_TOOLS = tag("c", "tools/hammer");
        public static final TagKey<Item> TIDE_HOOKS = tag("tide", "hooks");
        public static final TagKey<Item> TOOL_HOOK_FLIPPED = tag("tool_hook/flipped");
        public static final TagKey<Item> TOOL_HOOK_CENTERED = tag("tool_hook/centered");
        public static final TagKey<Item> TOOL_HOOK_UPRIGHT = tag("tool_hook/upright");

        public static final TagKey<Item> KEPT_WHEN_BROKEN = tag("kept_when_broken");
        public static final TagKey<Item> DESTROYED_WHEN_BROKEN = tag("destroyed_when_broken");
        public static final TagKey<Item> WAX_OR_TALLOW = tag("wax_or_tallow");
        public static final TagKey<Item> TANNABLE_HIDES = tag("tannable_hides");
        public static final TagKey<Item> FISH_TRAP_BAIT = tag("fish_trap_bait");
        public static final TagKey<Item> DRAWER_KEYS = tag("drawer_keys");
        public static final TagKey<Item> COMFORT_FOODS = tag("comfort_foods");
        public static final TagKey<Item> NOT_COMFORT_FOODS = tag("not_comfort_foods");
        public static final TagKey<Item> LARGE_TANNABLE_HIDES = tag("large_tannable_hides");
        public static final TagKey<Item> SMALL_TANNABLE_HIDES = tag("small_tannable_hides");
        public static final TagKey<Item> TANNING_AGENTS = tag("tanning_agents");
        public static final TagKey<Item> WORM_SEEKER_ITEMS = tag("worm_seeker_items");
        public static final TagKey<Item> BALLOONS = tag("balloons");
        public static final TagKey<Item> CACAO_LOGS = tag("cacao_logs");
        public static final TagKey<Item> PEAR_LOGS = tag("pear_logs");
        public static final TagKey<Item> AVOCADO_LOGS = tag("avocado_logs");
        public static final TagKey<Item> BANANA_LOGS = tag("banana_logs");
        public static final TagKey<Item> STRAW_GOLEM_HATS = tag("straw_golem_hats");
        public static final TagKey<Item> SULFUR_FIRE_BASE_BLOCKS = tag("sulfur_fire_base_blocks");
        public static final TagKey<Item> SULFUR_TORCHES = tag("c", "torches/sulfur");
        public static final TagKey<Item> SULFUR_DUSTS = tag("c", "dusts/sulfur");

        public static TagKey<Item> vehicles(VehicleKind kind) {
            return tag(kind.id + "s");
        }

        private static TagKey<Item> tag(String name) {
            return ItemTags.create(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, name));
        }

        private static TagKey<Item> tag(String namespace, String name) {
            return ItemTags.create(ResourceLocation.fromNamespaceAndPath(namespace, name));
        }
    }

    public static class Blocks {
        public static final TagKey<Block> PLOWABLE = tag("plowable");
        public static final TagKey<Block> PLACED_UNLIT = tag("placed_unlit");
        public static final TagKey<Block> CLEARED_BY_PLOW = tag("cleared_by_plow");
        public static final TagKey<Block> OFFGRID_CARPET_SEATS = tag("offgrid_carpet_seats");
        public static final TagKey<Block> OFFGRID_OVERLAYS = tag("offgrid", "can_overlay");
        public static final TagKey<Block> OFFGRID_LAYERS = tag("offgrid", "layers");
        public static final TagKey<Block> TAP_SUPPORTS = tag("tap_supports");
        public static final TagKey<Block> PANNING_SPOT_FLOOR = tag("panning_spot_floor");
        public static final TagKey<Block> CAUSES_PERIODIC_GEYSERS = tag("causes_periodic_geysers");
        public static final TagKey<Block> CAUSES_CONTINUOUS_GEYSERS = tag("causes_continuous_geysers");
        public static final TagKey<Block> SHAPE_DISTINCT_OVERLAYS = tag("shape_distinct_overlays");
        public static final TagKey<Block> BLAST_RESISTANT_LEAD = tag("blast_resistant_lead");
        public static final TagKey<Block> FAST_POUR_SOURCES = tag("fast_pour_sources");
        public static final TagKey<Block> HARVESTABLE_BY_HAND = tag("harvestable_by_hand");
        public static final TagKey<Block> NEEDS_AXE_TO_HARVEST = tag("needs_axe_to_harvest");
        public static final TagKey<Block> SWORD_HARVESTABLE = tag("sword_harvestable");
        public static final TagKey<Block> DROPS_BARK_WHEN_STRIPPED = tag("drops_bark_when_stripped");
        public static final TagKey<Block> NEEDS_HOE_TO_HARVEST = tag("needs_hoe_to_harvest");
        public static final TagKey<Block> CACAO_LOGS = tag("cacao_logs");
        public static final TagKey<Block> CACAO_LEAVES = tag("cacao_leaves");
        public static final TagKey<Block> PEAR_LOGS = tag("pear_logs");
        public static final TagKey<Block> PEAR_LEAVES = tag("pear_leaves");
        public static final TagKey<Block> AVOCADO_LOGS = tag("avocado_logs");
        public static final TagKey<Block> AVOCADO_LEAVES = tag("avocado_leaves");
        public static final TagKey<Block> BANANA_LOGS = tag("banana_logs");
        public static final TagKey<Block> BANANA_FRUIT_SUPPORTS = tag("banana_fruit_supports");
        public static final TagKey<Block> GROWS_PINECONES = tag("grows_pinecones");
        public static final TagKey<Block> STRAW_GOLEM_CROPS = tag("straw_golem_crops");
        public static final TagKey<Block> GOLEM_HEADS = tag("golem_heads");
        public static final TagKey<Block> SULFUR_FIRE_BASE_BLOCKS = tag("sulfur_fire_base_blocks");

        private static TagKey<Block> tag(String name) {
            return BlockTags.create(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, name));
        }

        private static TagKey<Block> tag(String namespace, String name) {
            return BlockTags.create(ResourceLocation.fromNamespaceAndPath(namespace, name));
        }
    }

    public static class Structures {
        public static final TagKey<Structure> DISABLED = TagKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "disabled"));
        public static final TagKey<Structure> IGNORES_NO_STRUCTURE_BIOMES = TagKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "ignores_no_structure_biomes"));
        public static final TagKey<Structure> AVOIDS_OCEAN = TagKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "avoids_ocean"));
        public static final TagKey<Structure> PATHFINDER_STANDALONE = TagKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "pathfinder_standalone"));
    }

    public static class Biomes {
        public static final TagKey<Biome> RESTRICTED_SPAWNS = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "restricted_spawns"));
        public static final TagKey<Biome> NO_STRUCTURES = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "no_structures"));
        public static final TagKey<Biome> HAS_GLOWING_FOG = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "has_glowing_fog"));
        public static final TagKey<Biome> HAS_THICK_FOG = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "has_thick_fog"));
        public static final TagKey<Biome> EVOKER_NIGHT_SPAWNS = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "evoker_night_spawns"));
    }

    public static class EntityTypes {
        public static final TagKey<EntityType<?>> DENY_SPAWN = tag("deny_spawn");
        public static final TagKey<EntityType<?>> DENY_NATURAL_SPAWN = tag("deny_natural_spawn");
        public static final TagKey<EntityType<?>> WORM_SEEKERS = tag("worm_seekers");
        public static final TagKey<EntityType<?>> ALLOWED_IN_RESTRICTED_BIOMES = tag("allowed_in_restricted_biomes");
        public static final TagKey<EntityType<?>> BALLOON_UNATTACHABLE = tag("balloon_unattachable");
        public static final TagKey<EntityType<?>> STATIC_HORSE_STATS = tag("static_horse_stats");
        public static final TagKey<EntityType<?>> RANGED_SKELETONS = tag("ranged_skeletons");
        public static final TagKey<EntityType<?>> PULLS_VEHICLES = tag("pulls_vehicles");
        public static final TagKey<EntityType<?>> NOT_PETTABLE = tag("not_pettable");

        private static TagKey<EntityType<?>> tag(String name) {
            return TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, name));
        }
    }

    public static class DamageTypes {
        public static final TagKey<DamageType> CONTINUOUS = TagKey.create(Registries.DAMAGE_TYPE,
                ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "continuous"));
        public static final TagKey<DamageType> BRIEF_ADRENALINE = TagKey.create(Registries.DAMAGE_TYPE,
                ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "brief_adrenaline"));
    }

    public static class Fluids {
        public static final TagKey<Fluid> EXTINGUISHES_FIRE = tag("extinguishes_fire");
        public static final TagKey<Fluid> HYDRATES = tag("hydrates");

        private static TagKey<Fluid> tag(String name) {
            return TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, name));
        }
    }
}
