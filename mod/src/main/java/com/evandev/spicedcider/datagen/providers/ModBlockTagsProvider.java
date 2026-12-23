package com.evandev.spicedcider.datagen.providers;

import com.evandev.spicedcider.content.flowers.FlowerClusters;
import com.evandev.spicedcider.content.wallpaper.Wallpapers;
import com.evandev.spicedcider.compat.nomansland.TrimmedPlankShapes;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.nirvana.BurlapCarpets;
import com.evandev.spicedcider.registry.BundledLogs;
import com.evandev.spicedcider.registry.ModBlocks;
import com.evandev.spicedcider.registry.ModLeadBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.registries.DeferredBlock;
import com.evandev.spicedcider.registry.ModFireBlocks;
import com.evandev.spicedcider.registry.ModDecoBlocks;
import com.evandev.spicedcider.registry.ModLeadedGlassBlocks;
import com.evandev.spicedcider.registry.ModPaleGardenBlocks;
import com.evandev.spicedcider.registry.ModBuildingBlocks;
import com.evandev.spicedcider.registry.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ModBlockTagsProvider extends BlockTagsProvider {
    static final Map<String, String> CRATES = Map.ofEntries(
            Map.entry("orange", "orange_crate"),
            Map.entry("plum", "plum_crate"),
            Map.entry("hoary_apple", "hoary_apple_crate"),
            Map.entry("elderberry", "elderberry_crate"),
            Map.entry("passion_fruit", "passion_fruit_crate"),
            Map.entry("turnip", "turnip_crate"),
            Map.entry("goose_egg", "goose_egg_crate"),
            Map.entry("puffball_mushroom", "puffball_mushroom_crate"),
            Map.entry("walnut", "walnut_sack"),
            Map.entry("pine_nut", "pine_nut_sack"),
            Map.entry("bone_meal", "bone_meal_sack"));


    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, SpicedCider.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.CAST_IRON_BLOCK.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath("caverns_and_chasms", "tuff_tiles"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("caverns_and_chasms", "tuff_tile_stairs"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("caverns_and_chasms", "tuff_tile_slab"));

        this.tag(BlockTags.MINEABLE_WITH_SHOVEL)
                .add(ModBlocks.WORMY_DIRT.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE)
                .add(ModBlocks.WORM_CRATE.get())
                .add(ModBlocks.SLUICE_GRATE.get())
                .add(ModBlocks.GOLDEN_WORM_CRATE.get())
                .add(ModBlocks.TANNING_RACK.get())
                .add(ModBlocks.FISH_TRAP.get())
                .add(ModBlocks.DEAD_WOOD_BRANCH.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "puffball_mushroom_crate"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "goose_egg_crate"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "stripped_creaking_heart"));

        this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.DEPOSIT.get())
                .add(ModBlocks.DEEPSLATE_DEPOSIT.get())
                .add(ModBlocks.BLACKSTONE_DEPOSIT.get())
                .add(ModBlocks.GRAVESTONE.get())
                .add(ModBlocks.CRUCIBLE.get())
                .add(ModBlocks.SMELTERY.get());
        ModBlocks.MOULDS.values().forEach(mould -> this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(mould.get()));
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.ITEM_DRAWER.get(), ModBlocks.ITEM_DRAWER_DISTRIBUTOR.get());

        this.tag(BlockTags.NEEDS_STONE_TOOL)
                .add(ModBlocks.CAST_IRON_BLOCK.get());

        this.tag(BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks")))
                .add(ModBlocks.CAST_IRON_BLOCK.get())
                .add(ModBlocks.TALLOW_BLOCK.get())
                .add(ModBlocks.WORM_CRATE.get(), ModBlocks.GOLDEN_WORM_CRATE.get());
        CRATES.forEach((content, crate) -> {
            optional(BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks")), crate);
            optional(BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/" + content)), crate);
        });
        this.tag(BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/worm")))
                .add(ModBlocks.WORM_CRATE.get());
        this.tag(BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/golden_worm")))
                .add(ModBlocks.GOLDEN_WORM_CRATE.get());
        optional(BlockTags.MINEABLE_WITH_HOE, "bone_meal_sack");
        this.tag(BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/tallow")))
                .add(ModBlocks.TALLOW_BLOCK.get());
        this.tag(BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/cast_iron")))
                .add(ModBlocks.CAST_IRON_BLOCK.get());

        leadBlocks();
        burlapCarpets();
        candleHolderOverlays();
        bundledLogs();
        paleGarden();
        fireVariants();
        this.tag(BlockTags.SAPLINGS).add(ModBlocks.GLOAMWOOD_SAPLING.get());
        this.tag(BlockTags.SAPLINGS).add(ModBlocks.CACAO_SAPLING.get());
        this.tag(BlockTags.FLOWER_POTS).add(ModBlocks.POTTED_CACAO_SAPLING.get());
        this.tag(BlockTags.LEAVES).add(ModBlocks.CACAO_LEAVES.get());
        this.tag(ModTags.Blocks.CACAO_LOGS).add(ModBlocks.CACAO_LOG.get(), ModBlocks.CACAO_WOOD.get(), ModBlocks.STRIPPED_CACAO_LOG.get(), ModBlocks.STRIPPED_CACAO_WOOD.get());
        this.tag(BlockTags.LOGS_THAT_BURN).addTag(ModTags.Blocks.CACAO_LOGS);
        this.tag(BlockTags.FLOWERS).add(ModBlocks.CACAO_LEAVES.get());
        this.tag(Tags.Blocks.STRIPPED_LOGS).add(ModBlocks.STRIPPED_CACAO_LOG.get());
        this.tag(Tags.Blocks.STRIPPED_WOODS).add(ModBlocks.STRIPPED_CACAO_WOOD.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).addTag(ModTags.Blocks.CACAO_LOGS);
        this.tag(BlockTags.MINEABLE_WITH_HOE).add(ModBlocks.CACAO_LEAVES.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.CACAO_POD.get());
        this.tag(BlockTags.LEAVES).add(ModBlocks.FLOWERING_CACAO_LEAVES.get());
        this.tag(BlockTags.FLOWERS).add(ModBlocks.FLOWERING_CACAO_LEAVES.get());
        this.tag(BlockTags.MINEABLE_WITH_HOE).add(ModBlocks.FLOWERING_CACAO_LEAVES.get());
        this.tag(ModTags.Blocks.CACAO_LEAVES).add(ModBlocks.CACAO_LEAVES.get(), ModBlocks.FLOWERING_CACAO_LEAVES.get());

        this.tag(BlockTags.SAPLINGS).add(ModBlocks.PEAR_SAPLING.get());
        this.tag(BlockTags.FLOWER_POTS).add(ModBlocks.POTTED_PEAR_SAPLING.get());
        this.tag(ModTags.Blocks.PEAR_LEAVES).add(ModBlocks.PEAR_LEAVES.get(), ModBlocks.FLOWERING_PEAR_LEAVES.get());
        this.tag(BlockTags.LEAVES).addTag(ModTags.Blocks.PEAR_LEAVES);
        this.tag(BlockTags.MINEABLE_WITH_HOE).addTag(ModTags.Blocks.PEAR_LEAVES);
        this.tag(BlockTags.FLOWERS).add(ModBlocks.FLOWERING_PEAR_LEAVES.get());
        this.tag(ModTags.Blocks.PEAR_LOGS).add(ModBlocks.PEAR_LOG.get(), ModBlocks.PEAR_WOOD.get(), ModBlocks.STRIPPED_PEAR_LOG.get(), ModBlocks.STRIPPED_PEAR_WOOD.get());
        this.tag(BlockTags.LOGS_THAT_BURN).addTag(ModTags.Blocks.PEAR_LOGS);
        this.tag(BlockTags.MINEABLE_WITH_AXE).addTag(ModTags.Blocks.PEAR_LOGS);
        this.tag(Tags.Blocks.STRIPPED_LOGS).add(ModBlocks.STRIPPED_PEAR_LOG.get());
        this.tag(Tags.Blocks.STRIPPED_WOODS).add(ModBlocks.STRIPPED_PEAR_WOOD.get());

        this.tag(ModTags.Blocks.AVOCADO_LEAVES).add(ModBlocks.FLOWERING_AVOCADO_LEAVES.get())
                .addOptional(ResourceLocation.fromNamespaceAndPath("culturaldelights", "avocado_leaves"));
        this.tag(BlockTags.LEAVES).add(ModBlocks.FLOWERING_AVOCADO_LEAVES.get());
        this.tag(BlockTags.MINEABLE_WITH_HOE).add(ModBlocks.FLOWERING_AVOCADO_LEAVES.get());
        this.tag(BlockTags.FLOWERS).add(ModBlocks.FLOWERING_AVOCADO_LEAVES.get());
        this.tag(ModTags.Blocks.AVOCADO_LOGS).add(ModBlocks.AVOCADO_LOG.get(), ModBlocks.AVOCADO_WOOD.get(), ModBlocks.STRIPPED_AVOCADO_LOG.get(), ModBlocks.STRIPPED_AVOCADO_WOOD.get());
        this.tag(BlockTags.LOGS_THAT_BURN).addTag(ModTags.Blocks.AVOCADO_LOGS);
        this.tag(BlockTags.MINEABLE_WITH_AXE).addTag(ModTags.Blocks.AVOCADO_LOGS);
        this.tag(Tags.Blocks.STRIPPED_LOGS).add(ModBlocks.STRIPPED_AVOCADO_LOG.get());
        this.tag(Tags.Blocks.STRIPPED_WOODS).add(ModBlocks.STRIPPED_AVOCADO_WOOD.get());
        this.tag(BlockTags.SAPLINGS).add(ModBlocks.BANANA_SAPLING.get());
        this.tag(BlockTags.FLOWER_POTS).add(ModBlocks.POTTED_BANANA_SAPLING.get());
        this.tag(ModTags.Blocks.BANANA_FRUIT_SUPPORTS).add(ModBlocks.BANANA_CROWN.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.BANANA_CROWN.get());
        this.tag(BlockTags.REPLACEABLE_BY_TREES).add(ModBlocks.BANANA_FROND.get(), ModBlocks.WALL_BANANA_FROND.get());
        this.tag(ModTags.Blocks.BANANA_LOGS).add(ModBlocks.BANANA_LOG.get(), ModBlocks.BANANA_WOOD.get(), ModBlocks.STRIPPED_BANANA_LOG.get(), ModBlocks.STRIPPED_BANANA_WOOD.get());
        this.tag(BlockTags.LOGS_THAT_BURN).addTag(ModTags.Blocks.BANANA_LOGS);
        this.tag(BlockTags.MINEABLE_WITH_AXE).addTag(ModTags.Blocks.BANANA_LOGS);
        this.tag(Tags.Blocks.STRIPPED_LOGS).add(ModBlocks.STRIPPED_BANANA_LOG.get());
        this.tag(Tags.Blocks.STRIPPED_WOODS).add(ModBlocks.STRIPPED_BANANA_WOOD.get());
        this.tag(BlockTags.FLOWER_POTS).add(ModBlocks.POTTED_GLOAMWOOD_SAPLING.get());

        this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.ACHROMARINE.get(), ModBlocks.CHROMARINE.get(), ModBlocks.BUDDING_PRISMARINE.get(), ModBlocks.SMALL_PRISMARINE_BUD.get(),
                        ModBlocks.MEDIUM_PRISMARINE_BUD.get(), ModBlocks.LARGE_PRISMARINE_BUD.get(), ModBlocks.PRISMARINE_CLUSTER.get(), ModBlocks.SULFIDE.get(),
                        ModBlocks.SULFIDE_VENT.get(), ModBlocks.CALCITE_VENT.get(), ModBlocks.TUBEWORM.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.THERMAL_CALCITE.get(), ModBlocks.SMOLDERING_BASALT.get());
        this.tag(ModTags.Blocks.CAUSES_PERIODIC_GEYSERS).add(Blocks.MAGMA_BLOCK);
        this.tag(ModTags.Blocks.CAUSES_CONTINUOUS_GEYSERS).add(Blocks.LAVA);
        this.tag(BlockTags.MINEABLE_WITH_SHOVEL).add(ModBlocks.ALGAL_SAND.get(), ModBlocks.ALGAL_GRAVEL.get(), ModBlocks.DEEPSILT.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.DRIED_DEEPSILT.get(), ModBlocks.CUT_DRIED_DEEPSILT.get(), ModBlocks.POLISHED_DRIED_DEEPSILT.get(),
                ModBlocks.CHISELED_DRIED_DEEPSILT.get());
        this.tag(BlockTags.MINEABLE_WITH_HOE).add(ModBlocks.ALGAE.get());
        this.tag(BlockTags.SAND).add(ModBlocks.ALGAL_SAND.get(), ModBlocks.DEEPSILT.get());
        this.tag(BlockTags.DIRT).add(ModBlocks.ALGAE.get());
        this.tag(BlockTags.REPLACEABLE).add(ModBlocks.CHROMATIC_BRAMBLE.get(), ModBlocks.ACHROMATIC_BRAMBLE.get(), ModBlocks.TALL_CHROMATIC_BRAMBLE.get(), ModBlocks.TALL_ACHROMATIC_BRAMBLE.get());
        this.tag(BlockTags.CRYSTAL_SOUND_BLOCKS).add(ModBlocks.BUDDING_PRISMARINE.get());

        this.tag(BlockTags.STAIRS).add(ModBlocks.GLOWSTONE_BRICK_STAIRS.get());
        this.tag(BlockTags.SLABS).add(ModBlocks.GLOWSTONE_BRICK_SLAB.get());
        this.tag(BlockTags.WALLS).add(ModBlocks.GLOWSTONE_BRICK_WALL.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.GLOWSTONE_BRICKS.get())
                .add(ModBlocks.GLOWSTONE_BRICK_STAIRS.get())
                .add(ModBlocks.GLOWSTONE_BRICK_SLAB.get())
                .add(ModBlocks.GLOWSTONE_BRICK_WALL.get())
                .add(ModBlocks.CHISELED_GLOWSTONE_BRICKS.get())
                .add(ModBlocks.POLISHED_GLOWSTONE_PILLAR.get());

        if (ModBlocks.POLISHED_GLOWSTONE_STAIRS != null) {
            this.tag(BlockTags.STAIRS).addOptional(ModBlocks.POLISHED_GLOWSTONE_STAIRS.getId());
            this.tag(BlockTags.SLABS).addOptional(ModBlocks.POLISHED_GLOWSTONE_SLAB.getId());
            this.tag(BlockTags.WALLS).addOptional(ModBlocks.POLISHED_GLOWSTONE_WALL.getId());
            this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
                    .addOptional(ModBlocks.POLISHED_GLOWSTONE_STAIRS.getId())
                    .addOptional(ModBlocks.POLISHED_GLOWSTONE_SLAB.getId())
                    .addOptional(ModBlocks.POLISHED_GLOWSTONE_WALL.getId());
        }

        for (ModBuildingBlocks.Def def : ModBuildingBlocks.DEFS) {
            switch (def.kind()) {
                case STAIRS -> this.tag(BlockTags.STAIRS).addOptional(def.location());
                case SLAB -> this.tag(BlockTags.SLABS).addOptional(def.location());
                case WALL -> this.tag(BlockTags.WALLS).addOptional(def.location());
                default -> {
                }
            }
            for (String tool : def.tool().split(",")) {
                switch (tool) {
                    case "none" -> {
                    }
                    case "axe" -> this.tag(BlockTags.MINEABLE_WITH_AXE).addOptional(def.location());
                    case "shovel" -> this.tag(BlockTags.MINEABLE_WITH_SHOVEL).addOptional(def.location());
                    case "hoe" -> this.tag(BlockTags.MINEABLE_WITH_HOE).addOptional(def.location());
                    default -> this.tag(BlockTags.MINEABLE_WITH_PICKAXE).addOptional(def.location());
                }
            }
            if (def.needs() != null) {
                this.tag(switch (def.needs()) {
                    case "diamond" -> BlockTags.NEEDS_DIAMOND_TOOL;
                    case "iron" -> BlockTags.NEEDS_IRON_TOOL;
                    default -> BlockTags.NEEDS_STONE_TOOL;
                }).addOptional(def.location());
            }
        }


        if (ModBlocks.TWISTED_SIGN != null) {
            this.tag(BlockTags.STANDING_SIGNS).addOptional(ModBlocks.TWISTED_SIGN.getId());
            this.tag(BlockTags.WALL_SIGNS).addOptional(ModBlocks.TWISTED_WALL_SIGN.getId());
            this.tag(BlockTags.CEILING_HANGING_SIGNS).addOptional(ModBlocks.TWISTED_HANGING_SIGN.getId());
            this.tag(BlockTags.WALL_HANGING_SIGNS).addOptional(ModBlocks.TWISTED_WALL_HANGING_SIGN.getId());
        }

        ModLeadedGlassBlocks.BLOCKS.forEach(glass -> this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(glass.get()));
        optional(BlockTags.MINEABLE_WITH_PICKAXE, ModDecoBlocks.createBlockIds());
    }

    private void paleGarden() {
        List<ResourceLocation> jacks = ModPaleGardenBlocks.JACK_O_LANTERNS.stream().map(DeferredBlock::getId).toList();
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(ModPaleGardenBlocks.PALE_PUMPKIN.get(), ModPaleGardenBlocks.CARVED_PALE_PUMPKIN.get());
        optional(BlockTags.MINEABLE_WITH_AXE, jacks);
        this.tag(Tags.Blocks.PUMPKINS_NORMAL).add(ModPaleGardenBlocks.PALE_PUMPKIN.get());
        this.tag(Tags.Blocks.PUMPKINS_CARVED).add(ModPaleGardenBlocks.CARVED_PALE_PUMPKIN.get());
        optional(Tags.Blocks.PUMPKINS_JACK_O_LANTERNS, jacks);
        this.tag(BlockTags.ENDERMAN_HOLDABLE).add(ModPaleGardenBlocks.PALE_PUMPKIN.get());
        this.tag(ModTags.Blocks.GOLEM_HEADS).add(ModPaleGardenBlocks.CARVED_PALE_PUMPKIN.get());
        optional(ModTags.Blocks.GOLEM_HEADS, jacks);
        this.tag(ModTags.Blocks.GOLEM_HEADS).add(Blocks.CARVED_PUMPKIN, Blocks.JACK_O_LANTERN)
                .addOptional(ResourceLocation.fromNamespaceAndPath("abundant_atmosphere", "carved_gourdnut"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("autumnity", "soul_jack_o_lantern"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("autumnity", "redstone_jack_o_lantern"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("autumnity", "ender_jack_o_lantern"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("autumnity", "cupric_jack_o_lantern"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("infernalexp", "glowlight_jack_o_lantern"));
        this.tag(BlockTags.SMALL_FLOWERS).add(ModPaleGardenBlocks.PALE_ROSE.get());
        this.tag(BlockTags.SWORD_EFFICIENT).add(ModPaleGardenBlocks.PALE_BUSH.get(), ModPaleGardenBlocks.TALL_PALE_BUSH.get());
        this.tag(BlockTags.REPLACEABLE_BY_TREES).add(ModPaleGardenBlocks.PALE_BUSH.get(), ModPaleGardenBlocks.TALL_PALE_BUSH.get(), ModBlocks.PLACED_STICK.get());
        this.tag(BlockTags.FLOWER_POTS).add(ModPaleGardenBlocks.POTS.stream().map(DeferredBlock::get).toArray(Block[]::new));
        this.tag(BlockTags.FLOWER_POTS).addOptional(ResourceLocation.fromNamespaceAndPath("spicedcider", "potted_cactus_flower"));
        this.tag(BlockTags.FIRE).add(ModFireBlocks.SULFUR_FIRE.get());
        this.tag(BlockTags.CAMPFIRES).add(ModFireBlocks.SULFUR_CAMPFIRE.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(ModFireBlocks.SULFUR_CAMPFIRE.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModFireBlocks.SULFUR_LANTERN.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.TIN_LANTERN.get(), ModBlocks.BRONZE_LADDER.get());
        this.tag(BlockTags.CLIMBABLE).add(ModBlocks.BRONZE_LADDER.get());
        this.tag(BlockTags.WALL_POST_OVERRIDE).add(ModFireBlocks.SULFUR_TORCH.get());
    }

    private void fireVariants() {
        optional(BlockTags.CANDLES, "sulfur_candle", "glowlight_candle");
        optional(BlockTags.CANDLE_CAKES, "sulfur_candle_cake", "glowlight_candle_cake");
        optional(BlockTags.MINEABLE_WITH_PICKAXE, "sulfur_brazier");
        optional(BlockTags.MINEABLE_WITH_AXE, "large_sulfur_jack_o_lantern_slice", "dwarf_spruce_sulfur_torch", "dwarf_spruce_plant_sulfur_torch");
        optional(BlockTags.SWORD_EFFICIENT, "large_sulfur_jack_o_lantern_slice");
        optional(Tags.Blocks.PUMPKINS_JACK_O_LANTERNS, "large_sulfur_jack_o_lantern_slice");
        optional(BlockTags.create(ResourceLocation.fromNamespaceAndPath("farmersdelight", "mineable/knife")), "large_sulfur_jack_o_lantern_slice");
        optional(BlockTags.create(ResourceLocation.fromNamespaceAndPath("supplementaries", "sconces")), "sconce_sulfur", "sconce_wall_sulfur");
        optional(BlockTags.create(ResourceLocation.fromNamespaceAndPath("supplementaries", "candle_holders")),
                "candle_holder_sulfur", "candle_holder_glowlight", "gold_candle_holder_sulfur", "gold_candle_holder_glowlight");
        optional(BlockTags.create(ResourceLocation.fromNamespaceAndPath("caverns_and_chasms", "braziers")), "sulfur_brazier");
        String[] pits = {"calcite_sulfur_fire_ring", "dimstone_glowlight_fire_ring", "dripstone_cupric_fire_ring"};
        String[] pyres = {"sulfur_pyre", "glowlight_pyre", "cupric_pyre"};
        optional(BlockTags.MINEABLE_WITH_PICKAXE, pits);
        optional(BlockTags.MINEABLE_WITH_PICKAXE, pyres);
        optional(BlockTags.CAMPFIRES, pits);
        optional(BlockTags.create(ResourceLocation.fromNamespaceAndPath("blockbox", "braziers")), pyres);
    }

    private void optional(TagKey<Block> tag, List<ResourceLocation> ids) {
        var builder = this.tag(tag);
        for (ResourceLocation id : ids) builder.addOptional(id);
    }

    private void optional(TagKey<Block> tag, String... ids) {
        var builder = this.tag(tag);
        for (String id : ids) builder.addOptional(ResourceLocation.fromNamespaceAndPath("spicedcider", id));
    }

    private void leadBlocks() {
        Block chain = ModLeadBlocks.LEAD_CHAIN.get();
        Block bars = ModLeadBlocks.LEAD_BARS.get();
        Block grate = ModLeadBlocks.LEAD_GRATE.get();
        Block weight = ModLeadBlocks.LEAD_WEIGHT.get();
        this.tag(blockTag("c", "chains")).add(chain);
        this.tag(blockTag("minecraft", "chains")).add(chain);
        this.tag(blockTag("snowrealmagic", "containables")).add(chain);
        for (String offgrid : List.of("can_blocklog", "can_overlay")) {
            this.tag(blockTag("offgrid", offgrid)).add(chain, bars);
        }
        this.tag(blockTag("minecraft", "bars")).add(bars);
        this.tag(blockTag("connectiblechains", "chain_connectible")).add(bars);
        this.tag(blockTag("amendments", "bubble_column_passable")).add(grate);
        this.tag(blockTag("dynamiccrosshair", "interactable")).add(weight);
        ModLeadBlocks.blocks().forEach(block -> {
            this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(block.get());
            this.tag(BlockTags.NEEDS_STONE_TOOL).add(block.get());
        });
        var resistant = this.tag(ModTags.Blocks.BLAST_RESISTANT_LEAD)
                .addOptional(ResourceLocation.fromNamespaceAndPath("modestmining", "lead_block"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("modestmining", "raw_lead_block"));
        var dampening = this.tag(BlockTags.OCCLUDES_VIBRATION_SIGNALS)
                .addOptional(ResourceLocation.fromNamespaceAndPath("modestmining", "lead_block"));
        for (ModBuildingBlocks.Def def : ModBuildingBlocks.DEFS) {
            if (!"modestmining:lead_block".equals(def.properties())) continue;
            resistant.addOptional(def.location());
            dampening.addOptional(def.location());
        }
    }

    private void candleHolderOverlays() {
        var overlay = this.tag(blockTag("offgrid", "can_overlay"));
        for (String id : List.of("candle_holder_sulfur", "candle_holder_glowlight", "gold_candle_holder_sulfur", "gold_candle_holder_glowlight")) {
            overlay.addOptional(ResourceLocation.fromNamespaceAndPath("spicedcider", id));
        }
    }

    private void burlapCarpets() {
        for (String kind : BurlapCarpets.KINDS) {
            TagKey<Block> carpets = blockTag("spicedcider", kind + "_carpets");
            for (TagKey<Block> tag : List.of(blockTag("offgrid", "can_overlay"), blockTag("offgrid", "layers"), BlockTags.DAMPENS_VIBRATIONS)) {
                this.tag(tag).addOptionalTag(carpets.location());
            }
        }
    }

    public static List<String> bundledLogBases() {
        List<String> bases = new java.util.ArrayList<>(List.of("bundled_cherry_posts", "bundled_stripped_cherry_posts"));
        for (BundledLogs.Wood wood : BundledLogs.WOODS) {
            bases.add("bundled_" + wood.name() + "_logs");
            if (wood.hasStripped()) bases.add("bundled_stripped_" + wood.name() + "_logs");
        }
        return bases;
    }

    public static List<String> bundledLogShapes(String suffix) {
        return bundledLogBases().stream().map(base -> base.substring(0, base.length() - 1) + suffix).toList();
    }

    private void bundledLogs() {
        for (String stairs : bundledLogShapes("_stairs")) {
            this.tag(BlockTags.MINEABLE_WITH_AXE).addOptional(ResourceLocation.fromNamespaceAndPath("spicedcider", stairs));
            this.tag(BlockTags.WOODEN_STAIRS).addOptional(ResourceLocation.fromNamespaceAndPath("spicedcider", stairs));
        }
        for (String slab : bundledLogShapes("_slab")) {
            this.tag(BlockTags.MINEABLE_WITH_AXE).addOptional(ResourceLocation.fromNamespaceAndPath("spicedcider", slab));
            this.tag(BlockTags.WOODEN_SLABS).addOptional(ResourceLocation.fromNamespaceAndPath("spicedcider", slab));
        }
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(Wallpapers.WALLPAPER.get());
        this.tag(Wallpapers.WALLPAPERABLE).addTag(BlockTags.PLANKS);
        this.tag(FlowerClusters.NO_CLUSTERS)
                .addOptionalTag(ResourceLocation.fromNamespaceAndPath("farmersdelight", "wild_crops"))
                .addOptionalTag(ResourceLocation.fromNamespaceAndPath("wilderflowers", "wildflowers"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("wilderflowers", "clovers"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("supplementaries", "wild_flax"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("nirvana", "wild_hemp"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("nomansland", "clover_patch"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("nomansland", "rafflesia"));
        for (String wood : TrimmedPlankShapes.WOODS) {
            ResourceLocation stairs = ResourceLocation.fromNamespaceAndPath("spicedcider", "trimmed_" + wood + "_stairs");
            ResourceLocation slab = ResourceLocation.fromNamespaceAndPath("spicedcider", "trimmed_" + wood + "_slab");
            this.tag(BlockTags.MINEABLE_WITH_AXE).addOptional(stairs).addOptional(slab);
            this.tag(BlockTags.WOODEN_STAIRS).addOptional(stairs);
            this.tag(BlockTags.WOODEN_SLABS).addOptional(slab);
        }
        for (String post : List.of("cherry_post", "stripped_cherry_post", "cut_cherry_post", "cut_stripped_cherry_post",
                "bundled_cherry_posts", "bundled_stripped_cherry_posts")) {
            this.tag(BlockTags.MINEABLE_WITH_AXE).addOptional(ResourceLocation.fromNamespaceAndPath("spicedcider", post));
        }
        for (BundledLogs.Wood wood : BundledLogs.WOODS) {
            this.tag(BlockTags.MINEABLE_WITH_AXE).addOptional(ResourceLocation.fromNamespaceAndPath("spicedcider", "bundled_" + wood.name() + "_logs"));
            if (wood.hasStripped()) {
                this.tag(BlockTags.MINEABLE_WITH_AXE).addOptional(ResourceLocation.fromNamespaceAndPath("spicedcider", "bundled_stripped_" + wood.name() + "_logs"));
            }
        }
    }

    private static TagKey<Block> blockTag(String namespace, String path) {
        return BlockTags.create(ResourceLocation.fromNamespaceAndPath(namespace, path));
    }
}
