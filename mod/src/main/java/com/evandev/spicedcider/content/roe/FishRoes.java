package com.evandev.spicedcider.content.roe;

import com.evandev.spicedcider.registry.ModBlocks;
import com.evandev.spicedcider.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class FishRoes {

    public record Species(ResourceLocation fish, RoeMedium medium, boolean large) {
        public String roeName() {
            return this.fish.getPath() + "_roe";
        }
    }

    public record Roe(Species species, DeferredBlock<RoeBlock> block, DeferredItem<RoeItem> item) {
    }

    public static final List<Species> SPECIES = new ArrayList<>();
    public static final List<Roe> ROES = new ArrayList<>();

    private static Map<EntityType<?>, Roe> byFish;

    static {
        water("minecraft", "cod", "salmon", "pufferfish", "tropical_fish");
        water("upgrade_aquatic", "pike", "perch", "lionfish");
        water("environmental", "koi");
        water("nomansland", "billhook_bass");
        water("caverns_and_chasms", "cavefish");
        water("tide", "anchovy", "angelfish", "anglerfish", "black_crappie", "bluegill", "brook_trout", "carp",
                "catfish", "cave_eel", "deep_grouper", "devils_hole_pupfish", "flounder", "guppy", "mackerel",
                "mooneye", "rainbow_trout", "red_snapper", "snook", "walleye", "white_crappie");
        large("tide", RoeMedium.WATER, "arapaima", "coelacanth", "mahi_mahi", "manta_ray", "sailfish", "sturgeon",
                "swordfish", "tuna");
        add("tide", RoeMedium.LAVA, false, "ash_perch", "crimson_fangjaw", "ember_koi", "inferno_guppy",
                "magma_mackerel", "obsidian_pike", "soulscale", "warped_guppy", "witherfin");
        large("tide", RoeMedium.LAVA, "blazing_swordfish");
        add("tide", RoeMedium.TEARS, false, "chorus_cod", "elytrout", "ender_glider", "enderfin", "endergazer",
                "pale_clubfish", "violet_carp", "voidseeker");
        large("tide", RoeMedium.TEARS, "snatcher_squid");
    }

    private static void water(String namespace, String... paths) {
        add(namespace, RoeMedium.WATER, false, paths);
    }

    private static void large(String namespace, RoeMedium medium, String... paths) {
        add(namespace, medium, true, paths);
    }

    private static void add(String namespace, RoeMedium medium, boolean large, String... paths) {
        for (String path : paths) {
            SPECIES.add(new Species(ResourceLocation.fromNamespaceAndPath(namespace, path), medium, large));
        }
    }

    public static void register() {
        for (Species species : SPECIES) {
            String namespace = species.fish().getNamespace();
            if (!namespace.equals("minecraft") && !ModList.get().isLoaded(namespace)) continue;
            DeferredBlock<RoeBlock> block = ModBlocks.BLOCKS.register(species.roeName(),
                    () -> new RoeBlock(species, BlockBehaviour.Properties.ofFullCopy(Blocks.FROGSPAWN)));
            DeferredItem<RoeItem> item = ModItems.ITEMS.register(species.roeName(),
                    () -> new RoeItem(block.get(), itemProperties(species)));
            ROES.add(new Roe(species, block, item));
        }
    }

    private static Item.Properties itemProperties(Species species) {
        Item.Properties properties = new Item.Properties().stacksTo(16);
        return species.medium() == RoeMedium.LAVA ? properties.fireResistant() : properties;
    }

    @Nullable
    public static Roe forFish(EntityType<?> type) {
        if (byFish == null) {
            Map<EntityType<?>, Roe> map = new IdentityHashMap<>();
            for (Roe roe : ROES) {
                BuiltInRegistries.ENTITY_TYPE.getOptional(roe.species().fish()).ifPresent(fish -> map.put(fish, roe));
            }
            byFish = map;
        }
        return byFish.get(type);
    }

    public static Block[] blocks() {
        return ROES.stream().map(roe -> (Block) roe.block().get()).toArray(Block[]::new);
    }

    public static void addToTabs(BuildCreativeModeTabContentsEvent event, CreativeModeTab.TabVisibility vis) {
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            ROES.forEach(roe -> event.accept(roe.item().get(), vis));
        }
    }
}
