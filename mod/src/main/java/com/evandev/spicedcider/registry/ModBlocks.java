package com.evandev.spicedcider.registry;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.architectspalette.ArchitectsPaletteCompat;
import com.evandev.spicedcider.compat.blockbox.FineWoodPalisades;
import com.evandev.spicedcider.compat.bountifulfares.BountifulFaresCompat;
import com.evandev.spicedcider.compat.chimes.RedBambooChimes;
import com.evandev.spicedcider.compat.farmersdelight.FarmersDelightCompat;
import com.evandev.spicedcider.compat.infernalexp.InfernalExpansionCompat;
import com.evandev.spicedcider.compat.nomansland.Geese;
import com.evandev.spicedcider.compat.supplementaries.PrismarineRods;
import com.evandev.spicedcider.content.block.FirefliesBlock;
import com.evandev.spicedcider.content.block.MiningChargeBlock;
import com.evandev.spicedcider.content.block.PlacedStickBlock;
import com.evandev.spicedcider.content.block.BranchBlock;
import com.evandev.spicedcider.content.block.AlgalBlock;
import com.evandev.spicedcider.content.block.BuddingPrismarineBlock;
import com.evandev.spicedcider.content.block.CacaoPodBlock;
import com.evandev.spicedcider.content.block.FruitLeavesBlock;
import com.evandev.spicedcider.content.block.FruitLogBlock;
import com.evandev.spicedcider.content.block.FruitCrownBlock;
import com.evandev.spicedcider.content.block.WallFrondBlock;
import com.evandev.spicedcider.content.block.FrondBlock;
import com.evandev.spicedcider.content.block.HangingFruitBlock;
import com.evandev.spicedcider.content.block.SandySaplingBlock;
import com.evandev.spicedcider.content.block.SideFruitBlock;
import com.evandev.spicedcider.content.block.sluice.SluiceGrateBlock;
import com.evandev.spicedcider.content.drawer.DrawerDistributorBlock;
import com.evandev.spicedcider.content.drawer.ItemDrawerBlock;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.core.registries.BuiltInRegistries;
import com.evandev.spicedcider.content.block.PrismarineClusterBlock;
import com.evandev.spicedcider.content.block.TallUnderwaterBrambleBlock;
import com.evandev.spicedcider.content.block.TemporaryCobwebBlock;
import com.evandev.spicedcider.content.block.MetalLadderBlock;
import com.evandev.spicedcider.content.block.TanningRackBlock;
import com.evandev.spicedcider.content.block.GraveBlock;
import com.evandev.spicedcider.content.block.GravestoneBlock;
import com.evandev.spicedcider.content.block.TubewormBlock;
import com.evandev.spicedcider.content.block.UnderwaterBrambleBlock;
import com.evandev.spicedcider.content.block.VentBlock;
import com.evandev.spicedcider.content.block.geyser.SmolderingBasaltBlock;
import com.evandev.spicedcider.content.block.geyser.ThermalCalciteBlock;
import com.evandev.spicedcider.content.block.MintCropBlock;
import com.evandev.spicedcider.content.casting.CrucibleBlock;
import com.evandev.spicedcider.content.casting.MouldBlock;
import com.evandev.spicedcider.content.casting.MouldShape;
import com.evandev.spicedcider.content.casting.smeltery.SmelteryBlock;
import com.evandev.spicedcider.content.fishtrap.FishTrapBlock;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.fml.ModList;
import com.evandev.spicedcider.compat.vanillabackport.StrippedCreakingHeartBlock;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(SpicedCider.MOD_ID);

    public static final DeferredBlock<Block> PLACED_STICK = BLOCKS.register("placed_stick",
            () -> new PlacedStickBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).noCollission().instabreak()
                    .sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY).ignitedByLava()));

    public static final DeferredBlock<Block> DEAD_WOOD_BRANCH = BLOCKS.register("dead_wood_branch",
            () -> new BranchBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).noCollission().noOcclusion().strength(0.1F)
                    .sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY).ignitedByLava()));

    @Nullable
    public static final DeferredBlock<Block> MINT_CROP = ModList.get().isLoaded("culturaldelights")
            ? BLOCKS.register("mint_crop", () -> new MintCropBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.CROP)
                    .pushReaction(PushReaction.DESTROY)))
            : null;

    public static final DeferredBlock<Block> TEMPORARY_COBWEB = BLOCKS.register("temporary_cobweb",
            () -> new TemporaryCobwebBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.COBWEB)));

    public static final DeferredBlock<Block> CAST_IRON_BLOCK = BLOCKS.register("cast_iron_block",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)));

    public static final DeferredBlock<Block> CRUCIBLE = BLOCKS.register("crucible",
            () -> new CrucibleBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).sound(SoundType.DECORATED_POT).strength(0.6F).noOcclusion().pushReaction(PushReaction.DESTROY)));

    public static final Map<MouldShape, DeferredBlock<Block>> MOULDS = moulds();

    public static final DeferredBlock<Block> SMELTERY = BLOCKS.register("smeltery",
            () -> new SmelteryBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_RED).sound(SoundType.DEEPSLATE_BRICKS).strength(3.0F, 6.0F).requiresCorrectToolForDrops().pushReaction(PushReaction.BLOCK).lightLevel(SmelteryBlock::lightLevel)));

    public static final DeferredBlock<Block> TALLOW_BLOCK = BLOCKS.register("tallow_block",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.HONEYCOMB_BLOCK)));

    public static final DeferredBlock<LiquidBlock> WAX = BLOCKS.register("wax",
            () -> new LiquidBlock(ModFluids.WAX.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).mapColor(MapColor.COLOR_YELLOW)));
    public static final DeferredBlock<LiquidBlock> SOAPY_WATER = BLOCKS.register("soapy_water",
            () -> new LiquidBlock(ModFluids.SOAPY_WATER.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).mapColor(MapColor.SNOW)));
    public static final DeferredBlock<LiquidBlock> LATEX = BLOCKS.register("latex",
            () -> new LiquidBlock(ModFluids.LATEX.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).mapColor(MapColor.COLOR_LIGHT_GRAY)));

    public static final DeferredBlock<LiquidBlock> RESIN = BLOCKS.register("resin",
            () -> new LiquidBlock(ModFluids.RESIN.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).mapColor(MapColor.TERRACOTTA_ORANGE)));
    public static final DeferredBlock<LiquidBlock> MAPLE_SYRUP = BLOCKS.register("maple_syrup",
            () -> new LiquidBlock(ModFluids.MAPLE_SYRUP.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).mapColor(MapColor.COLOR_ORANGE)));

    public static final DeferredBlock<LiquidBlock> RESIN_OIL = BLOCKS.register("resin_oil",
            () -> new LiquidBlock(ModFluids.RESIN_OIL.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).mapColor(MapColor.COLOR_BROWN)));

    public static final DeferredBlock<Block> WORMY_DIRT = BLOCKS.register("wormy_dirt",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT)));

    public static final DeferredBlock<Block> DEPOSIT = BLOCKS.register("deposit",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3.0F).requiresCorrectToolForDrops()));

    public static final DeferredBlock<Block> DEEPSLATE_DEPOSIT = BLOCKS.register("deepslate_deposit",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).strength(4.5F, 3.0F).requiresCorrectToolForDrops()));

    public static final DeferredBlock<Block> BLACKSTONE_DEPOSIT = BLOCKS.register("blackstone_deposit",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BLACKSTONE).strength(3.0F, 6.0F).requiresCorrectToolForDrops()));

    public static final DeferredBlock<Block> WORM_CRATE = BLOCKS.register("worm_crate",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL)));

    public static final DeferredBlock<Block> GOLDEN_WORM_CRATE = BLOCKS.register("golden_worm_crate",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL)));

    public static final DeferredBlock<Block> TIN_LANTERN = BLOCKS.register("tin_lantern",
            () -> new LanternBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.LANTERN)));

    public static final DeferredBlock<Block> BRONZE_LADDER = BLOCKS.register("bronze_ladder",
            () -> new MetalLadderBlock(BlockBehaviour.Properties.of().forceSolidOff().strength(0.8F).sound(SoundType.COPPER).noOcclusion().pushReaction(PushReaction.DESTROY)));

    private static final boolean FINE_WOOD_PALISADES = ModList.get().isLoaded("supplementaries") && ModList.get().isLoaded("blockbox");

    @Nullable
    public static final DeferredBlock<Block> SPIKED_FINE_WOOD_PALISADE = FINE_WOOD_PALISADES
            ? BLOCKS.register("spiked_fine_wood_palisade", () -> FineWoodPalisades.spiked(fineWoodPalisade()))
            : null;

    @Nullable
    public static final DeferredBlock<Block> FINE_WOOD_PALISADE = FINE_WOOD_PALISADES
            ? BLOCKS.register("fine_wood_palisade", () -> FineWoodPalisades.plain(SPIKED_FINE_WOOD_PALISADE, fineWoodPalisade()))
            : null;

    @Nullable
    public static final DeferredBlock<Block> STRIPPED_CREAKING_HEART = ModList.get().isLoaded("vanillabackport")
            ? BLOCKS.register("stripped_creaking_heart", () -> new StrippedCreakingHeartBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).strength(10.0F)))
            : null;

    public static final DeferredBlock<Block> TANNING_RACK = BLOCKS.register("tanning_rack",
            () -> new TanningRackBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0F).sound(SoundType.WOOD)
                    .noOcclusion().forceSolidOff().ignitedByLava().pushReaction(PushReaction.DESTROY)));

    public static final DeferredBlock<Block> FIREFLIES = BLOCKS.register("fireflies",
            () -> new FirefliesBlock(BlockBehaviour.Properties.of().mapColor(MapColor.NONE).noCollission().instabreak().replaceable()
                    .sound(ModSounds.FIREFLIES).noOcclusion().pushReaction(PushReaction.DESTROY)
                    .lightLevel(state -> state.getValue(FirefliesBlock.LIT) ? 9 : 0)));

    public static final DeferredBlock<Block> MINING_CHARGE = BLOCKS.register("mining_charge",
            () -> new MiningChargeBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instabreak()
                    .sound(SoundType.METAL).noOcclusion().ignitedByLava().isRedstoneConductor((s, l, p) -> false)));

    public static final DeferredBlock<Block> FISH_TRAP = BLOCKS.register("fish_trap",
            () -> new FishTrapBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0F).sound(SoundType.WOOD)
                    .noOcclusion().ignitedByLava()));

    public static final DeferredBlock<Block> ITEM_DRAWER = BLOCKS.register("item_drawer",
            () -> new ItemDrawerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLUE)
                    .strength(3.0F, 1200.0F).sound(SoundType.NETHERITE_BLOCK)));

    public static final DeferredBlock<Block> ITEM_DRAWER_DISTRIBUTOR = BLOCKS.register("item_drawer_distributor",
            () -> new DrawerDistributorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLUE)
                    .strength(3.0F, 1200.0F).sound(SoundType.NETHERITE_BLOCK)));

    public static final DeferredBlock<Block> GRAVESTONE = BLOCKS.register("gravestone",
            () -> new GravestoneBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(2.0F, 6.0F).noOcclusion().requiresCorrectToolForDrops()));

    public static final DeferredBlock<GraveBlock> GRAVE = BLOCKS.register("grave",
            () -> new GraveBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(-1.0F, 3600000.0F).noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK)));

    @Nullable
    public static final DeferredBlock<Block> BONDED_HIDE = bondedHide("bonded_hide", MapColor.COLOR_BROWN, false);
    @Nullable
    public static final DeferredBlock<Block> BONDED_HOGLIN_HIDE = bondedHide("bonded_hoglin_hide", MapColor.TERRACOTTA_RED, true);

    @Nullable
    public static final DeferredBlock<Block> ORANGE_CRATE = fruitCrate("orange_crate");
    @Nullable
    public static final DeferredBlock<Block> PLUM_CRATE = fruitCrate("plum_crate");
    @Nullable
    public static final DeferredBlock<Block> HOARY_APPLE_CRATE = fruitCrate("hoary_apple_crate");
    @Nullable
    public static final DeferredBlock<Block> ELDERBERRY_CRATE = fruitCrate("elderberry_crate");
    @Nullable
    public static final DeferredBlock<Block> PASSION_FRUIT_CRATE = fruitCrate("passion_fruit_crate");
    @Nullable
    public static final DeferredBlock<Block> TURNIP_CRATE = fruitCrate("turnip_crate");
    @Nullable
    public static final DeferredBlock<Block> GOOSE_EGG_CRATE = Geese.EGGS
            ? BLOCKS.register("goose_egg_crate", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(1.5F).sound(SoundType.WOOD).ignitedByLava()))
            : null;
    @Nullable
    public static final DeferredBlock<Block> WALNUT_SACK = nutSack("walnut_sack");
    @Nullable
    public static final DeferredBlock<Block> PINE_NUT_SACK = nutSack("pine_nut_sack");
    @Nullable
    public static final DeferredBlock<Block> BONE_MEAL_SACK = ModList.get().isLoaded("quark")
            ? BLOCKS.register("bone_meal_sack", () -> new Block(sackProperties(MapColor.QUARTZ)))
            : null;
    @Nullable
    public static final DeferredBlock<Block> PUFFBALL_MUSHROOM_CRATE = ModList.get().isLoaded("abundant_atmosphere")
            ? BLOCKS.register("puffball_mushroom_crate", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL)))
            : null;

    static {
        BLOCKS.addAlias(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "rich_gravel"), ResourceLocation.withDefaultNamespace("gravel"));
        if (FINE_WOOD_PALISADE != null) {
            BLOCKS.addAlias(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "fine_wood_wall"), FINE_WOOD_PALISADE.getId());
        }
        if (PUFFBALL_MUSHROOM_CRATE != null) {
            BLOCKS.addAlias(ResourceLocation.fromNamespaceAndPath("abundantdelight", "puffball_mushroom_crate"), PUFFBALL_MUSHROOM_CRATE.getId());
        }
        if (ModList.get().isLoaded("supplementaries") && ModList.get().isLoaded("upgrade_aquatic")) {
            PrismarineRods.register(BLOCKS);
        }
        if (ModList.get().isLoaded("chimes")) {
            RedBambooChimes.registerBlocks(BLOCKS);
        }
    }

    public static final DeferredBlock<SaplingBlock> GLOAMWOOD_SAPLING = BLOCKS.register("gloamwood_sapling",
            () -> new SaplingBlock(new TreeGrower("gloamwood", Optional.empty(), Optional.of(ModTreeFeatures.GLOAMWOOD), Optional.empty()),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING).mapColor(MapColor.PLANT)));
    public static final DeferredBlock<FlowerPotBlock> POTTED_GLOAMWOOD_SAPLING = BLOCKS.register("potted_gloamwood_sapling",
            () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, GLOAMWOOD_SAPLING, BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_OAK_SAPLING)));

    public static final DeferredBlock<Block> STRIPPED_CACAO_LOG = BLOCKS.register("stripped_cacao_log",
            () -> new FruitLogBlock(() -> null, fruitLogProperties(MapColor.COLOR_PINK)));
    public static final DeferredBlock<Block> STRIPPED_CACAO_WOOD = BLOCKS.register("stripped_cacao_wood",
            () -> new FruitLogBlock(() -> null, fruitLogProperties(MapColor.COLOR_PINK)));
    public static final DeferredBlock<Block> CACAO_LOG = BLOCKS.register("cacao_log",
            () -> new FruitLogBlock(STRIPPED_CACAO_LOG, fruitLogProperties(MapColor.TERRACOTTA_BROWN)));
    public static final DeferredBlock<Block> CACAO_WOOD = BLOCKS.register("cacao_wood",
            () -> new FruitLogBlock(STRIPPED_CACAO_WOOD, fruitLogProperties(MapColor.TERRACOTTA_BROWN)));
    public static final DeferredBlock<Block> CACAO_LEAVES = BLOCKS.register("cacao_leaves",
            () -> new FruitLeavesBlock(ModBlocks.CACAO_POD, false, BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_LEAVES)));
    public static final DeferredBlock<Block> FLOWERING_CACAO_LEAVES = BLOCKS.register("flowering_cacao_leaves",
            () -> new FruitLeavesBlock(ModBlocks.CACAO_POD, BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_LEAVES)));
    public static final DeferredBlock<Block> CACAO_POD = BLOCKS.register("cacao_pod",
            () -> new CacaoPodBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.COCOA)));
    public static final DeferredBlock<SaplingBlock> CACAO_SAPLING = BLOCKS.register("cacao_sapling",
            () -> new SaplingBlock(new TreeGrower("cacao", Optional.empty(), Optional.of(ModTreeFeatures.CACAO), Optional.empty()),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_SAPLING)));
    public static final DeferredBlock<FlowerPotBlock> POTTED_CACAO_SAPLING = BLOCKS.register("potted_cacao_sapling",
            () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, CACAO_SAPLING, BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_JUNGLE_SAPLING)));

    public static final DeferredBlock<Block> STRIPPED_PEAR_LOG = BLOCKS.register("stripped_pear_log",
            () -> new FruitLogBlock(() -> null, fruitLogProperties(MapColor.TERRACOTTA_PINK)));
    public static final DeferredBlock<Block> STRIPPED_PEAR_WOOD = BLOCKS.register("stripped_pear_wood",
            () -> new FruitLogBlock(() -> null, fruitLogProperties(MapColor.TERRACOTTA_PINK)));
    public static final DeferredBlock<Block> PEAR_LOG = BLOCKS.register("pear_log",
            () -> new FruitLogBlock(STRIPPED_PEAR_LOG, fruitLogProperties(MapColor.TERRACOTTA_GRAY)));
    public static final DeferredBlock<Block> PEAR_WOOD = BLOCKS.register("pear_wood",
            () -> new FruitLogBlock(STRIPPED_PEAR_WOOD, fruitLogProperties(MapColor.TERRACOTTA_GRAY)));
    public static final DeferredBlock<Block> PEAR_LEAVES = BLOCKS.register("pear_leaves",
            () -> new FruitLeavesBlock(ModBlocks.HANGING_PEAR, false, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)));
    public static final DeferredBlock<Block> FLOWERING_PEAR_LEAVES = BLOCKS.register("flowering_pear_leaves",
            () -> new FruitLeavesBlock(ModBlocks.HANGING_PEAR, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)));
    public static final DeferredBlock<Block> HANGING_PEAR = BLOCKS.register("hanging_pear",
            () -> new HangingFruitBlock(ModTags.Blocks.PEAR_LEAVES, ResourceLocation.fromNamespaceAndPath("nomansland", "pear"), BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH).mapColor(MapColor.PLANT).sound(SoundType.AZALEA)));
    public static final DeferredBlock<SaplingBlock> PEAR_SAPLING = BLOCKS.register("pear_sapling",
            () -> new SaplingBlock(new TreeGrower("pear", Optional.empty(), Optional.of(ModTreeFeatures.PEAR), Optional.empty()),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)));
    public static final DeferredBlock<FlowerPotBlock> POTTED_PEAR_SAPLING = BLOCKS.register("potted_pear_sapling",
            () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, PEAR_SAPLING, BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_OAK_SAPLING)));

    public static final DeferredBlock<Block> STRIPPED_AVOCADO_LOG = BLOCKS.register("stripped_avocado_log",
            () -> new FruitLogBlock(() -> null, fruitLogProperties(MapColor.TERRACOTTA_ORANGE)));
    public static final DeferredBlock<Block> STRIPPED_AVOCADO_WOOD = BLOCKS.register("stripped_avocado_wood",
            () -> new FruitLogBlock(() -> null, fruitLogProperties(MapColor.TERRACOTTA_ORANGE)));
    public static final DeferredBlock<Block> AVOCADO_LOG = BLOCKS.register("avocado_log",
            () -> new FruitLogBlock(STRIPPED_AVOCADO_LOG, fruitLogProperties(MapColor.PODZOL)));
    public static final DeferredBlock<Block> AVOCADO_WOOD = BLOCKS.register("avocado_wood",
            () -> new FruitLogBlock(STRIPPED_AVOCADO_WOOD, fruitLogProperties(MapColor.PODZOL)));
    public static final DeferredBlock<Block> FLOWERING_AVOCADO_LEAVES = BLOCKS.register("flowering_avocado_leaves",
            () -> new FruitLeavesBlock(ModBlocks.HANGING_AVOCADO, BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_LEAVES)));
    public static final DeferredBlock<Block> HANGING_AVOCADO = BLOCKS.register("hanging_avocado",
            () -> new HangingFruitBlock(ModTags.Blocks.AVOCADO_LEAVES, ResourceLocation.fromNamespaceAndPath("culturaldelights", "avocado"),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH).mapColor(MapColor.PLANT).sound(SoundType.AZALEA)));

    public static final DeferredBlock<Block> STRIPPED_BANANA_LOG = BLOCKS.register("stripped_banana_log",
            () -> new FruitLogBlock(() -> null, fruitLogProperties(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<Block> STRIPPED_BANANA_WOOD = BLOCKS.register("stripped_banana_wood",
            () -> new FruitLogBlock(() -> null, fruitLogProperties(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<Block> BANANA_LOG = BLOCKS.register("banana_log",
            () -> new FruitLogBlock(STRIPPED_BANANA_LOG, fruitLogProperties(MapColor.TERRACOTTA_GREEN)));
    public static final DeferredBlock<Block> BANANA_WOOD = BLOCKS.register("banana_wood",
            () -> new FruitLogBlock(STRIPPED_BANANA_WOOD, fruitLogProperties(MapColor.TERRACOTTA_GREEN)));
    public static final DeferredBlock<Block> BANANA_CROWN = BLOCKS.register("banana_crown",
            () -> new FruitCrownBlock(ModBlocks.HANGING_BANANA, BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_LOG).mapColor(MapColor.TERRACOTTA_GREEN)));
    public static final DeferredBlock<Block> BANANA_FROND = BLOCKS.register("banana_frond", () -> new FrondBlock(frondProperties()));
    public static final DeferredBlock<Block> WALL_BANANA_FROND = BLOCKS.register("wall_banana_frond", () -> new WallFrondBlock(frondProperties()));
    public static final DeferredBlock<Block> HANGING_BANANA = BLOCKS.register("hanging_banana",
            () -> new SideFruitBlock(ModTags.Blocks.BANANA_FRUIT_SUPPORTS, ResourceLocation.fromNamespaceAndPath("neapolitan", "banana_bunch"), HangingFruitBlock.BUNCH_SHAPES,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH).mapColor(MapColor.PLANT).sound(SoundType.AZALEA)));
    public static final DeferredBlock<SaplingBlock> BANANA_SAPLING = BLOCKS.register("banana_sapling",
            () -> new SandySaplingBlock(new TreeGrower("banana", Optional.empty(), Optional.of(ModTreeFeatures.BANANA), Optional.empty()),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_SAPLING)));
    public static final DeferredBlock<FlowerPotBlock> POTTED_BANANA_SAPLING = BLOCKS.register("potted_banana_sapling",
            () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, BANANA_SAPLING, BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_JUNGLE_SAPLING)));

    public static final DeferredBlock<Block> DEEPSILT = BLOCKS.register("deepsilt",
            () -> new ColoredFallingBlock(new ColorRGBA(0x3a3a3a), BlockBehaviour.Properties.ofFullCopy(Blocks.SAND).mapColor(MapColor.COLOR_BLACK).sound(ModSounds.SILT)));
    public static final DeferredBlock<Block> DRIED_DEEPSILT = BLOCKS.register("dried_deepsilt", () -> new Block(driedDeepsiltProperties()));
    public static final DeferredBlock<Block> CUT_DRIED_DEEPSILT = BLOCKS.register("cut_dried_deepsilt", () -> new Block(driedDeepsiltProperties()));
    public static final DeferredBlock<Block> POLISHED_DRIED_DEEPSILT = BLOCKS.register("polished_dried_deepsilt", () -> new Block(driedDeepsiltProperties()));
    public static final DeferredBlock<Block> CHISELED_DRIED_DEEPSILT = BLOCKS.register("chiseled_dried_deepsilt", () -> new Block(driedDeepsiltProperties()));

    public static final DeferredBlock<Block> ALGAE = BLOCKS.register("algae",
            () -> new AlgalBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.MOSS_BLOCK).mapColor(MapColor.COLOR_GREEN).sound(ModSounds.ALGAE), Blocks.DIRT));
    public static final DeferredBlock<Block> ALGAL_SAND = BLOCKS.register("algal_sand",
            () -> new AlgalBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SAND).mapColor(MapColor.COLOR_LIGHT_GREEN).sound(ModSounds.ALGAL_SAND), Blocks.SAND));
    public static final DeferredBlock<Block> ALGAL_GRAVEL = BLOCKS.register("algal_gravel",
            () -> new AlgalBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GRAVEL).mapColor(MapColor.COLOR_LIGHT_GREEN).sound(ModSounds.ALGAL_GRAVEL), Blocks.GRAVEL));

    public static final DeferredBlock<Block> ACHROMARINE = BLOCKS.register("achromarine",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.PRISMARINE)));
    public static final DeferredBlock<Block> CHROMARINE = BLOCKS.register("chromarine",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.PRISMARINE).sound(ModSounds.CHROMARINE)));
    public static final DeferredBlock<Block> BUDDING_PRISMARINE = BLOCKS.register("budding_prismarine",
            () -> new BuddingPrismarineBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BUDDING_AMETHYST).mapColor(MapColor.COLOR_CYAN).sound(SoundType.STONE).randomTicks()));
    public static final DeferredBlock<Block> SMALL_PRISMARINE_BUD = BLOCKS.register("small_prismarine_bud",
            () -> new PrismarineClusterBlock(3, 4, BlockBehaviour.Properties.ofFullCopy(Blocks.SMALL_AMETHYST_BUD).mapColor(MapColor.COLOR_CYAN).sound(ModSounds.PRISMARINE_CLUSTER).lightLevel(state -> 0)));
    public static final DeferredBlock<Block> MEDIUM_PRISMARINE_BUD = BLOCKS.register("medium_prismarine_bud",
            () -> new PrismarineClusterBlock(4, 3, BlockBehaviour.Properties.ofFullCopy(Blocks.MEDIUM_AMETHYST_BUD).mapColor(MapColor.COLOR_CYAN).sound(ModSounds.PRISMARINE_CLUSTER).lightLevel(state -> 0)));
    public static final DeferredBlock<Block> LARGE_PRISMARINE_BUD = BLOCKS.register("large_prismarine_bud",
            () -> new PrismarineClusterBlock(5, 3, BlockBehaviour.Properties.ofFullCopy(Blocks.LARGE_AMETHYST_BUD).mapColor(MapColor.COLOR_CYAN).sound(ModSounds.PRISMARINE_CLUSTER).lightLevel(state -> 0)));
    public static final DeferredBlock<Block> PRISMARINE_CLUSTER = BLOCKS.register("prismarine_cluster",
            () -> new PrismarineClusterBlock(7, 3, BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_CLUSTER).mapColor(MapColor.COLOR_CYAN).sound(ModSounds.PRISMARINE_CLUSTER).lightLevel(state -> 0)));

    public static final DeferredBlock<Block> SULFIDE = BLOCKS.register("sulfide",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.CALCITE).mapColor(MapColor.TERRACOTTA_BLACK)));
    public static final DeferredBlock<Block> SULFIDE_VENT = BLOCKS.register("sulfide_vent",
            () -> new VentBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CALCITE).mapColor(MapColor.TERRACOTTA_BLACK).noOcclusion(), ModParticleTypes.BLACK_VENT_SMOKE));
    public static final DeferredBlock<Block> CALCITE_VENT = BLOCKS.register("calcite_vent",
            () -> new VentBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CALCITE).noOcclusion(), ModParticleTypes.WHITE_VENT_SMOKE));
    public static final DeferredBlock<Block> THERMAL_CALCITE = BLOCKS.register("thermal_calcite",
            () -> new ThermalCalciteBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CALCITE).mapColor(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<Block> SMOLDERING_BASALT = BLOCKS.register("smoldering_basalt",
            () -> new SmolderingBasaltBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BASALT).lightLevel(state -> 3)));
    public static final DeferredBlock<Block> TUBEWORM = BLOCKS.register("tubeworm",
            () -> new TubewormBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TUBE_CORAL_BLOCK).mapColor(MapColor.COLOR_RED).noOcclusion().strength(0.5F).sound(SoundType.CORAL_BLOCK)));

    public static final DeferredBlock<Block> CHROMATIC_BRAMBLE = BLOCKS.register("chromatic_bramble",
            () -> new UnderwaterBrambleBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DEAD_BUSH).mapColor(MapColor.COLOR_PURPLE).sound(SoundType.WET_GRASS)));
    public static final DeferredBlock<Block> TALL_CHROMATIC_BRAMBLE = BLOCKS.register("tall_chromatic_bramble",
            () -> new TallUnderwaterBrambleBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_GRASS).mapColor(MapColor.COLOR_PURPLE).sound(SoundType.WET_GRASS)));
    public static final DeferredBlock<Block> ACHROMATIC_BRAMBLE = BLOCKS.register("achromatic_bramble",
            () -> new UnderwaterBrambleBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DEAD_BUSH).mapColor(MapColor.COLOR_LIGHT_GRAY).sound(SoundType.WET_GRASS)));
    public static final DeferredBlock<Block> TALL_ACHROMATIC_BRAMBLE = BLOCKS.register("tall_achromatic_bramble",
            () -> new TallUnderwaterBrambleBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_GRASS).mapColor(MapColor.COLOR_LIGHT_GRAY).sound(SoundType.WET_GRASS)));

    public static final DeferredBlock<Block> GLOWSTONE_BRICKS = BLOCKS.register("glowstone_bricks",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.GLOWSTONE)));
    public static final DeferredBlock<StairBlock> GLOWSTONE_BRICK_STAIRS = BLOCKS.register("glowstone_brick_stairs",
            () -> new StairBlock(GLOWSTONE_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.GLOWSTONE)));
    public static final DeferredBlock<SlabBlock> GLOWSTONE_BRICK_SLAB = BLOCKS.register("glowstone_brick_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLOWSTONE)));
    public static final DeferredBlock<WallBlock> GLOWSTONE_BRICK_WALL = BLOCKS.register("glowstone_brick_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLOWSTONE).forceSolidOn()));
    public static final DeferredBlock<Block> CHISELED_GLOWSTONE_BRICKS = BLOCKS.register("chiseled_glowstone_bricks",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.GLOWSTONE)));
    public static final DeferredBlock<RotatedPillarBlock> POLISHED_GLOWSTONE_PILLAR = BLOCKS.register("polished_glowstone_pillar",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLOWSTONE)));

    @Nullable
    public static final DeferredBlock<StairBlock> POLISHED_GLOWSTONE_STAIRS = InfernalExpansionCompat.isLoaded()
            ? BLOCKS.register("polished_glowstone_stairs", () -> new StairBlock(InfernalExpansionCompat.polishedGlowstone().defaultBlockState(),
            BlockBehaviour.Properties.ofFullCopy(InfernalExpansionCompat.polishedGlowstone())))
            : null;
    @Nullable
    public static final DeferredBlock<SlabBlock> POLISHED_GLOWSTONE_SLAB = InfernalExpansionCompat.isLoaded()
            ? BLOCKS.register("polished_glowstone_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(InfernalExpansionCompat.polishedGlowstone())))
            : null;
    @Nullable
    public static final DeferredBlock<WallBlock> POLISHED_GLOWSTONE_WALL = InfernalExpansionCompat.isLoaded()
            ? BLOCKS.register("polished_glowstone_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(InfernalExpansionCompat.polishedGlowstone()).forceSolidOn()))
            : null;

    @Nullable
    public static final DeferredBlock<Block> LUMINOUS_FUNGUS_COLONY = InfernalExpansionCompat.isLoaded() && FarmersDelightCompat.isLoaded()
            ? BLOCKS.register("luminous_fungus_colony", () -> FarmersDelightCompat.createFungusColony(InfernalExpansionCompat.LUMINOUS_FUNGUS, 6))
            : null;

    @Nullable
    public static final DeferredBlock<StandingSignBlock> TWISTED_SIGN = ArchitectsPaletteCompat.isLoaded()
            ? BLOCKS.register("twisted_sign", () -> new StandingSignBlock(ModWoodTypes.TWISTED,
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SIGN).mapColor(MapColor.COLOR_PURPLE)))
            : null;
    @Nullable
    public static final DeferredBlock<WallSignBlock> TWISTED_WALL_SIGN = ArchitectsPaletteCompat.isLoaded()
            ? BLOCKS.register("twisted_wall_sign", () -> new WallSignBlock(ModWoodTypes.TWISTED,
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_SIGN).mapColor(MapColor.COLOR_PURPLE).dropsLike(TWISTED_SIGN.get())))
            : null;
    @Nullable
    public static final DeferredBlock<CeilingHangingSignBlock> TWISTED_HANGING_SIGN = ArchitectsPaletteCompat.isLoaded()
            ? BLOCKS.register("twisted_hanging_sign", () -> new CeilingHangingSignBlock(ModWoodTypes.TWISTED,
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_HANGING_SIGN).mapColor(MapColor.COLOR_PURPLE)))
            : null;
    @Nullable
    public static final DeferredBlock<WallHangingSignBlock> TWISTED_WALL_HANGING_SIGN = ArchitectsPaletteCompat.isLoaded()
            ? BLOCKS.register("twisted_wall_hanging_sign", () -> new WallHangingSignBlock(ModWoodTypes.TWISTED,
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_HANGING_SIGN).mapColor(MapColor.COLOR_PURPLE).dropsLike(TWISTED_HANGING_SIGN.get())))
            : null;

    public static final DeferredBlock<Block> SLUICE_GRATE = BLOCKS.register("sluice_grate",
            () -> new SluiceGrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                    .strength(2.0F, 3.0F).sound(SoundType.WOOD).noOcclusion().ignitedByLava()
                    .isRedstoneConductor((state, level, pos) -> false).isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));

    private static BlockBehaviour.Properties frondProperties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().noOcclusion().sound(SoundType.AZALEA_LEAVES)
                .ignitedByLava().pushReaction(PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties fruitLogProperties(MapColor color) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_LOG).mapColor(color).noOcclusion().isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false);
    }

    private static BlockBehaviour.Properties driedDeepsiltProperties() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE).mapColor(MapColor.COLOR_BLACK).sound(ModSounds.DRIED_SILT);
    }


    private static BlockBehaviour.Properties fineWoodPalisade() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.WOOD).noOcclusion().ignitedByLava();
    }
    private static Fluid fluid(String namespace, String path) {
        return BuiltInRegistries.FLUID.get(ResourceLocation.fromNamespaceAndPath(namespace, path));
    }

    @Nullable
    private static DeferredBlock<Block> bondedHide(String name, MapColor color, boolean hoglin) {
        if (!ModList.get().isLoaded("quark") || hoglin && !ModList.get().isLoaded("mynethersdelight")) return null;
        return BLOCKS.register(name, () -> new Block(BlockBehaviour.Properties.of().mapColor(color).strength(0.4F)
                .sound(SoundType.WOOL).ignitedByLava()));
    }

    @Nullable
    private static DeferredBlock<Block> nutSack(String name) {
        return ModList.get().isLoaded("nomansland")
                ? BLOCKS.register(name, () -> new Block(sackProperties(MapColor.COLOR_BROWN)))
                : null;
    }

    private static BlockBehaviour.Properties sackProperties(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(0.5F).sound(SoundType.WOOL).ignitedByLava();
    }

    private static DeferredBlock<Block> fruitCrate(String name) {
        return BountifulFaresCompat.isLoaded()
                ? BLOCKS.register(name, () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL)))
                : null;
    }

    private static Map<MouldShape, DeferredBlock<Block>> moulds() {
        Map<MouldShape, DeferredBlock<Block>> map = new EnumMap<>(MouldShape.class);
        for (MouldShape shape : MouldShape.values()) {
            map.put(shape, BLOCKS.register(shape.getSerializedName() + "_mould", () -> new MouldBlock(shape, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_ORANGE).sound(SoundType.DECORATED_POT).strength(0.5F).noOcclusion().pushReaction(PushReaction.DESTROY))));
        }
        return map;
    }
}
