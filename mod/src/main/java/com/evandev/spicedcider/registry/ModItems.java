package com.evandev.spicedcider.registry;

import com.evandev.spicedcider.content.multiblock.CuboidBlockItem;
import com.evandev.spicedcider.content.item.VehicleItem;
import com.evandev.spicedcider.entities.vehicle.VehicleKind;
import com.evandev.spicedcider.entities.vehicle.VehicleWoods;
import com.evandev.spicedcider.content.block.FireflyItem;
import com.evandev.spicedcider.compat.boatload.LuminousBoats;
import com.evandev.spicedcider.compat.boatload.PowderyBoats;
import com.evandev.spicedcider.compat.boatload.TwistedBoats;
import com.evandev.spicedcider.compat.chimes.RedBambooChimes;
import com.evandev.spicedcider.compat.nomansland.Geese;
import com.evandev.spicedcider.compat.supplementaries.AmmoPouchRegistration;
import com.evandev.spicedcider.compat.amendments.HandcannonItem;
import com.evandev.spicedcider.compat.supplementaries.CanvasWaySigns;
import com.evandev.spicedcider.content.casting.CrucibleItem;
import com.evandev.spicedcider.content.casting.MouldShape;
import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.beams.BeamsCompat;
import com.evandev.spicedcider.compat.beams.BeamsContent;
import com.evandev.spicedcider.compat.beams.StoneBeams;
import com.evandev.spicedcider.compat.create.CreateItems;
import com.evandev.spicedcider.content.item.GooseEggItem;
import com.evandev.spicedcider.content.item.HandLanternItem;
import com.evandev.spicedcider.content.item.MeteorWandItem;
import com.evandev.spicedcider.content.item.MiningHelmetItem;
import com.evandev.spicedcider.content.item.PanItem;
import com.evandev.spicedcider.content.item.CrudeBowItem;
import com.evandev.spicedcider.content.item.MapInABottleItem;
import com.evandev.spicedcider.content.item.BalloonItem;
import com.evandev.spicedcider.content.item.InferniteCleaverItem;
import com.evandev.spicedcider.content.item.FireStrikerItem;
import com.evandev.spicedcider.content.item.MischiefArmorItem;
import com.evandev.spicedcider.content.item.PocketJukeboxItem;
import com.evandev.spicedcider.content.item.RuinedPageItem;
import com.evandev.spicedcider.content.item.LootPouchItem;
import com.evandev.spicedcider.compat.architectspalette.ArchitectsPaletteCompat;
import com.evandev.spicedcider.compat.farmersdelight.FarmersDelightCompat;
import com.evandev.spicedcider.compat.tide.TideCompat;
import com.evandev.spicedcider.content.item.musket.MusketAmmoItem;
import com.evandev.spicedcider.content.item.musket.MusketItem;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.ItemNameBlockItem;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SpicedCider.MOD_ID);
    public static final List<DeferredItem<Item>> LUMINOUS_BOATS = new ArrayList<>();
    public static final List<DeferredItem<Item>> POWDERY_BOATS = new ArrayList<>();
    public static final List<DeferredItem<Item>> TWISTED_BOATLOAD_BOATS = new ArrayList<>();

    public static final Map<VehicleKind, Map<String, DeferredItem<VehicleItem>>> VEHICLES = vehicles();
    public static final DeferredItem<VehicleItem> CART = VEHICLES.get(VehicleKind.CART).get("oak");
    public static final DeferredItem<VehicleItem> WAGON = VEHICLES.get(VehicleKind.WAGON).get("oak");
    public static final DeferredItem<VehicleItem> PLOW = VEHICLES.get(VehicleKind.PLOW).get("oak");

    public static final DeferredItem<Item> FIRE_STRIKER = ITEMS.register("fire_striker",
            () -> new FireStrikerItem(new Item.Properties()));

    public static final DeferredItem<Item> MUSKET = ITEMS.register("musket",
            () -> new MusketItem(new Item.Properties().durability(250)));
    public static final DeferredItem<Item> LEAD_CARTRIDGE = ITEMS.register("lead_cartridge",
            () -> new MusketAmmoItem(new Item.Properties(), MusketAmmoItem.Type.LEAD));
    public static final DeferredItem<Item> RUBBER_CARTRIDGE = ITEMS.register("rubber_cartridge",
            () -> new MusketAmmoItem(new Item.Properties(), MusketAmmoItem.Type.RUBBER));
    public static final DeferredItem<Item> SILVER_CARTRIDGE = ITEMS.register("silver_cartridge",
            () -> new MusketAmmoItem(new Item.Properties(), MusketAmmoItem.Type.SILVER));
    public static final DeferredItem<Item> AMMO_POUCH = ModList.get().isLoaded("supplementaries")
            ? ITEMS.register("ammo_pouch", AmmoPouchRegistration::createItem)
            : null;
    public static final DeferredItem<Item> HANDCANNON = ModList.get().isLoaded("amendments")
            ? ITEMS.register("handcannon", () -> new HandcannonItem(new Item.Properties().durability(250)))
            : null;
    public static final DeferredItem<Item> SKYWARD_FLASK = charm("skyward_flask");
    public static final DeferredItem<Item> LUCKY_HORSESHOE = charm("lucky_horseshoe");
    public static final DeferredItem<Item> SWIFTFOOT_ANKLET = charm("swiftfoot_anklet");
    public static final DeferredItem<Item> LIFE_CHARM = charm("life_charm");
    public static final DeferredItem<Item> THORN_RING = charm("thorn_ring");
    public static final DeferredItem<Item> STICKY_HAND = charm("sticky_hand");
    public static final DeferredItem<Item> DESTINY_KNOT = charm("destiny_knot");
    @Nullable
    public static final DeferredItem<Item> ENERGY_DRINK = ModList.get().isLoaded("modest_meals") ? charm("energy_drink") : null;
    public static final DeferredItem<Item> METEOR_WAND = ITEMS.register("meteor_wand",
            () -> new MeteorWandItem(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.RARE)));

    public static final DeferredItem<Item> CRUDE_BOW = ITEMS.register("crude_bow",
            () -> new CrudeBowItem(new Item.Properties().durability(96)));

    @Nullable
    public static final DeferredItem<Item> GRAPPLING_HOOK = TideCompat.isLoaded()
            ? ITEMS.register("grappling_hook",
            () -> TideCompat.createHookItem(new Item.Properties(), "item.spicedcider.grappling_hook.desc"))
            : null;
    @Nullable
    public static final DeferredItem<Item> STICKY_GRAPPLING_HOOK = TideCompat.isLoaded()
            ? ITEMS.register("sticky_grappling_hook",
            () -> TideCompat.createHookItem(new Item.Properties(), "item.spicedcider.sticky_grappling_hook.desc"))
            : null;

    @Nullable
    public static final DeferredItem<Item> FLUX_HOOK = tideHook("flux_hook");
    @Nullable
    public static final DeferredItem<Item> GOLD_HOOK = tideHook("gold_hook");
    @Nullable
    public static final DeferredItem<Item> HEAVY_HOOK = tideHook("heavy_hook");
    @Nullable
    public static final DeferredItem<Item> LIGHT_HOOK = tideHook("light_hook");
    @Nullable
    public static final DeferredItem<Item> DOUBLE_HOOK = tideHook("double_hook");
    @Nullable
    public static final DeferredItem<Item> ADAMANTITE_HOOK = tideHook("adamantite_hook");
    @Nullable
    public static final DeferredItem<Item> PRISMARITE_HOOK = tideHook("prismarite_hook");
    @Nullable
    public static final DeferredItem<Item> FEATHERLIGHT_HOOK = tideHook("featherlight_hook");
    @Nullable
    public static final DeferredItem<Item> NECROMIUM_HOOK = tideHook("necromium_hook");
    @Nullable
    public static final DeferredItem<Item> ADAMANTITE_FISHING_ROD = TideCompat.isLoaded()
            ? ITEMS.register("adamantite_fishing_rod",
            () -> TideCompat.createFishingRod(3, 512, new Item.Properties().fireResistant()))
            : null;

    public static final DeferredItem<Item> RUBBER_CABLE = ITEMS.register("rubber_cable",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> BLAST_PROOF_PLATING = ITEMS.register("blast_proof_plating",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> MISCHIEF_HELMET = ITEMS.register("mischief_helmet",
            () -> new MischiefArmorItem(ModArmorMaterials.MISCHIEF, ArmorItem.Type.HELMET,
                    new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(15))));
    public static final DeferredItem<Item> MISCHIEF_CHESTPLATE = ITEMS.register("mischief_chestplate",
            () -> new MischiefArmorItem(ModArmorMaterials.MISCHIEF, ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(15))));
    public static final DeferredItem<Item> MISCHIEF_LEGGINGS = ITEMS.register("mischief_leggings",
            () -> new MischiefArmorItem(ModArmorMaterials.MISCHIEF, ArmorItem.Type.LEGGINGS,
                    new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(15))));
    public static final DeferredItem<Item> MISCHIEF_BOOTS = ITEMS.register("mischief_boots",
            () -> new MischiefArmorItem(ModArmorMaterials.MISCHIEF, ArmorItem.Type.BOOTS,
                    new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(15))));

    public static final DeferredItem<Item> INFERNITE_CLEAVER = ITEMS.register("infernite_cleaver",
            () -> new InferniteCleaverItem(ModItemTiers.CLEAVER,
                    new Item.Properties().rarity(Rarity.RARE).stacksTo(1)
                            .attributes(DiggerItem.createAttributes(ModItemTiers.CLEAVER, 11.0F, -3.4F))));

    public static final DeferredItem<Item> PIGLIN_BROADSWORD = ITEMS.register("piglin_broadsword",
            () -> new SwordItem(Tiers.GOLD, new Item.Properties().attributes(SwordItem.createAttributes(Tiers.GOLD, 4, -2.8F))));
    public static final DeferredItem<Item> PIGLIN_BATTLEAXE = ITEMS.register("piglin_battleaxe",
            () -> new AxeItem(Tiers.GOLD, new Item.Properties().attributes(AxeItem.createAttributes(Tiers.GOLD, 7.0F, -3.1F))));

    public static final DeferredItem<Item> CAST_IRON_INGOT = ITEMS.register("cast_iron_ingot",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> CAST_IRON_NUGGET = ITEMS.register("cast_iron_nugget",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> CAST_IRON_BLOCK = ITEMS.register("cast_iron_block",
            () -> new BlockItem(ModBlocks.CAST_IRON_BLOCK.get(), new Item.Properties()));
    public static final DeferredItem<Item> CAST_IRON_SHEET = ITEMS.register("cast_iron_sheet",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> HAND_LANTERN = ITEMS.register("hand_lantern",
            () -> new HandLanternItem(new Item.Properties().stacksTo(1).component(ModDataComponents.LIT, false)));
    public static final DeferredItem<Item> MINING_HELMET = ITEMS.register("mining_helmet",
            () -> new MiningHelmetItem(new Item.Properties().component(ModDataComponents.LIT, false)));
    public static final DeferredItem<Item> PAN = ITEMS.register("pan",
            () -> new PanItem(new Item.Properties().stacksTo(1).durability(48)));
    @Nullable
    public static final DeferredItem<Item> CAST_IRON_BEAM = BeamsCompat.isLoaded()
            ? ITEMS.register("cast_iron_beam", BeamsContent::castIronBeam)
            : null;
    public static final Map<StoneBeams.Entry, DeferredItem<Item>> STONE_BEAMS = stoneBeams();
    public static final DeferredItem<Item> CRUCIBLE = ITEMS.register("crucible",
            () -> new CrucibleItem(ModBlocks.CRUCIBLE.get(), new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> SMELTERY = ITEMS.register("smeltery",
            () -> new CuboidBlockItem(ModBlocks.SMELTERY.get(), new Item.Properties()));
    public static final Map<MouldShape, DeferredItem<Item>> UNFIRED_MOULDS = moulds("unfired_%s_mould", false);
    public static final Map<MouldShape, DeferredItem<Item>> MOULDS = moulds("%s_mould", true);
    public static final Map<String, ResourceLocation> SHEET_INGOTS = sheetIngots();
    public static final Map<String, DeferredItem<Item>> METAL_SHEETS = metalSheets();

    public static final DeferredItem<Item> TALLOW = ITEMS.register("tallow",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> TALLOW_BLOCK = ITEMS.register("tallow_block",
            () -> new BlockItem(ModBlocks.TALLOW_BLOCK.get(), new Item.Properties()));

    public static final DeferredItem<Item> HIDE = ITEMS.register("hide",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> TANNING_RACK = ITEMS.register("tanning_rack",
            () -> new DoubleHighBlockItem(ModBlocks.TANNING_RACK.get(), new Item.Properties()));
    public static final DeferredItem<Item> GRAVESTONE = ITEMS.register("gravestone",
            () -> new BlockItem(ModBlocks.GRAVESTONE.get(), new Item.Properties()));
    @Nullable
    public static final DeferredItem<Item> BONDED_HIDE = optionalBlockItem("bonded_hide", ModBlocks.BONDED_HIDE);
    @Nullable
    public static final DeferredItem<Item> BONDED_HOGLIN_HIDE = optionalBlockItem("bonded_hoglin_hide", ModBlocks.BONDED_HOGLIN_HIDE);

    @Nullable
    public static final DeferredItem<Item> MOURNFUL_CLAY_STATUE = clayStatue("mournful_clay_statue");
    @Nullable
    public static final DeferredItem<Item> CHEERFUL_CLAY_STATUE = clayStatue("cheerful_clay_statue");

    public static final DeferredItem<Item> LATEX_BUCKET = ITEMS.register("latex_bucket",
            () -> new BucketItem(ModFluids.LATEX.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredItem<Item> RESIN_BUCKET = ITEMS.register("resin_bucket",
            () -> new BucketItem(ModFluids.RESIN.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredItem<Item> WAX_BUCKET = ITEMS.register("wax_bucket",
            () -> new BucketItem(ModFluids.WAX.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredItem<Item> SOAPY_WATER_BUCKET = ITEMS.register("soapy_water_bucket",
            () -> new BucketItem(ModFluids.SOAPY_WATER.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredItem<Item> MAPLE_SYRUP_BUCKET = ITEMS.register("maple_syrup_bucket",
            () -> new BucketItem(ModFluids.MAPLE_SYRUP.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredItem<Item> RESIN_OIL_BUCKET = ITEMS.register("resin_oil_bucket",
            () -> new BucketItem(ModFluids.RESIN_OIL.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredItem<Item> LATEX_BOTTLE = ITEMS.register("latex_bottle",
            () -> new Item(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)));

    public static final DeferredItem<Item> WORM = ITEMS.register("worm",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> GOLDEN_WORM = ITEMS.register("golden_worm",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> GRUB = ITEMS.register("grub",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> MINNOW = ITEMS.register("minnow",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> FIREFLY = ITEMS.register("firefly",
            () -> new FireflyItem(ModBlocks.FIREFLIES.get(), new Item.Properties()));
    public static final DeferredItem<Item> MINING_CHARGE = ITEMS.register("mining_charge",
            () -> new BlockItem(ModBlocks.MINING_CHARGE.get(), new Item.Properties()));
    public static final DeferredItem<Item> FISH_TRAP = ITEMS.register("fish_trap",
            () -> new BlockItem(ModBlocks.FISH_TRAP.get(), new Item.Properties()));

    public static final DeferredItem<Item> ITEM_DRAWER = ITEMS.register("item_drawer",
            () -> new BlockItem(ModBlocks.ITEM_DRAWER.get(), new Item.Properties()));

    public static final DeferredItem<Item> ITEM_DRAWER_DISTRIBUTOR = ITEMS.register("item_drawer_distributor",
            () -> new BlockItem(ModBlocks.ITEM_DRAWER_DISTRIBUTOR.get(), new Item.Properties()));
    @Nullable
    public static final DeferredItem<Item> MINT_SEEDS = ModBlocks.MINT_CROP != null
            ? ITEMS.register("mint_seeds", () -> new ItemNameBlockItem(ModBlocks.MINT_CROP.get(), new Item.Properties()))
            : null;
    public static final DeferredItem<BlockItem> WORMY_DIRT = ITEMS.registerSimpleBlockItem(ModBlocks.WORMY_DIRT);
    public static final DeferredItem<BlockItem> DEAD_WOOD_BRANCH = ITEMS.registerSimpleBlockItem(ModBlocks.DEAD_WOOD_BRANCH);
    public static final DeferredItem<BlockItem> GLOAMWOOD_SAPLING = ITEMS.registerSimpleBlockItem(ModBlocks.GLOAMWOOD_SAPLING);
    public static final DeferredItem<BlockItem> WORM_CRATE = ITEMS.registerSimpleBlockItem(ModBlocks.WORM_CRATE);
    public static final DeferredItem<Item> MAP_IN_A_BOTTLE = ITEMS.register("map_in_a_bottle",
            () -> new MapInABottleItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> SEED_POUCH = ITEMS.register("seed_pouch",
            () -> new LootPouchItem(new Item.Properties().stacksTo(16), "gameplay/seed_pouch"));
    public static final DeferredItem<Item> TRAVELERS_POUCH = ITEMS.register("travelers_pouch",
            () -> new LootPouchItem(new Item.Properties().stacksTo(16), "gameplay/travelers_pouch"));
    public static final DeferredItem<Item> WITCHS_POUCH = ITEMS.register("witchs_pouch",
            () -> new LootPouchItem(new Item.Properties().stacksTo(16), "gameplay/witchs_pouch"));
    public static final DeferredItem<Item> BAIT_CAN = ITEMS.register("bait_can",
            () -> new LootPouchItem(new Item.Properties().stacksTo(16), "gameplay/bait_can"));
    public static final DeferredItem<Item> TIN_CAN = ITEMS.register("tin_can",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> RUINED_PAGE = ITEMS.register("ruined_page",
            () -> new RuinedPageItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> GEODE = ITEMS.register("geode",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> DEEPSLATE_GEODE = ITEMS.register("deepslate_geode",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> BLACKSTONE_GEODE = ITEMS.register("blackstone_geode",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<BlockItem> DEPOSIT = ITEMS.registerSimpleBlockItem(ModBlocks.DEPOSIT);
    public static final DeferredItem<BlockItem> DEEPSLATE_DEPOSIT = ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_DEPOSIT);
    public static final DeferredItem<BlockItem> BLACKSTONE_DEPOSIT = ITEMS.registerSimpleBlockItem(ModBlocks.BLACKSTONE_DEPOSIT);
    public static final DeferredItem<BlockItem> GOLDEN_WORM_CRATE = ITEMS.registerSimpleBlockItem(ModBlocks.GOLDEN_WORM_CRATE);
    public static final DeferredItem<BlockItem> TIN_LANTERN = ITEMS.registerSimpleBlockItem(ModBlocks.TIN_LANTERN);
    public static final DeferredItem<BlockItem> BRONZE_LADDER = ITEMS.registerSimpleBlockItem(ModBlocks.BRONZE_LADDER);
    static {
        if (ModList.get().isLoaded("supplementaries") && ModList.get().isLoaded("farmersdelight")) {
            CanvasWaySigns.register(ITEMS);
        }
        if (ModList.get().isLoaded("chimes")) {
            RedBambooChimes.registerItems(ITEMS);
        }
        if (ModList.get().isLoaded("boatload") && ModList.get().isLoaded("blueprint") && ModList.get().isLoaded("infernalexp")) {
            LUMINOUS_BOATS.addAll(LuminousBoats.register(ITEMS));
        }
        if (ModList.get().isLoaded("boatload") && ModList.get().isLoaded("blueprint") && ModList.get().isLoaded("mynethersdelight")) {
            POWDERY_BOATS.addAll(PowderyBoats.register(ITEMS));
        }
    }

    public static final DeferredItem<Item> DIAMOND_PLATING = ITEMS.registerSimpleItem("diamond_plating");
    @Nullable
    public static final DeferredItem<Item> INCOMPLETE_DIAMOND_PLATING = ModList.get().isLoaded("create")
            ? ITEMS.register("incomplete_diamond_plating", CreateItems::incompleteDiamondPlating)
            : null;

    static {
        ITEMS.addAlias(ResourceLocation.fromNamespaceAndPath("spicedcider", "diamond_sheet"), ResourceLocation.fromNamespaceAndPath("spicedcider", "diamond_plating"));
        ITEMS.addAlias(ResourceLocation.fromNamespaceAndPath("spicedcider", "rich_gravel"), ResourceLocation.withDefaultNamespace("gravel"));
        ITEMS.addAlias(ResourceLocation.fromNamespaceAndPath("spicedcider", "lead_ball"), LEAD_CARTRIDGE.getId());
        ITEMS.addAlias(ResourceLocation.fromNamespaceAndPath("spicedcider", "thorns_charm"), THORN_RING.getId());
        ITEMS.addAlias(ResourceLocation.fromNamespaceAndPath("spicedcider", "rubber_ball"), RUBBER_CARTRIDGE.getId());
        ITEMS.addAlias(ResourceLocation.fromNamespaceAndPath("spicedcider", "silver_ball"), SILVER_CARTRIDGE.getId());
        ITEMS.addAlias(ResourceLocation.fromNamespaceAndPath("spicedcider", "copper_pan"), ResourceLocation.fromNamespaceAndPath("spicedcider", "pan"));
        if (ModBlocks.FINE_WOOD_PALISADE != null) {
            ITEMS.addAlias(ResourceLocation.fromNamespaceAndPath("spicedcider", "fine_wood_wall"), ResourceLocation.fromNamespaceAndPath("spicedcider", "fine_wood_palisade"));
        }
    }

    @Nullable
    public static final DeferredItem<Item> UNFINISHED_BOW = ModList.get().isLoaded("create")
            ? ITEMS.register("unfinished_bow", CreateItems::unfinishedBow)
            : null;
    @Nullable
    public static final DeferredItem<Item> GOOSE_EGG = Geese.EGGS
            ? ITEMS.register("goose_egg", () -> new GooseEggItem(new Item.Properties().stacksTo(16))) : null;
    public static final DeferredItem<BlockItem> STRIPPED_CREAKING_HEART = ModBlocks.STRIPPED_CREAKING_HEART != null ? ITEMS.registerSimpleBlockItem(ModBlocks.STRIPPED_CREAKING_HEART) : null;
    public static final DeferredItem<BlockItem> FINE_WOOD_PALISADE = ModBlocks.FINE_WOOD_PALISADE != null ? ITEMS.registerSimpleBlockItem(ModBlocks.FINE_WOOD_PALISADE) : null;
    public static final DeferredItem<BlockItem> SPIKED_FINE_WOOD_PALISADE = ModBlocks.SPIKED_FINE_WOOD_PALISADE != null ? ITEMS.registerSimpleBlockItem(ModBlocks.SPIKED_FINE_WOOD_PALISADE) : null;
    @Nullable
    public static final DeferredItem<BlockItem> ORANGE_CRATE = ModBlocks.ORANGE_CRATE != null ? ITEMS.registerSimpleBlockItem(ModBlocks.ORANGE_CRATE) : null;
    @Nullable
    public static final DeferredItem<BlockItem> PLUM_CRATE = ModBlocks.PLUM_CRATE != null ? ITEMS.registerSimpleBlockItem(ModBlocks.PLUM_CRATE) : null;
    @Nullable
    public static final DeferredItem<BlockItem> HOARY_APPLE_CRATE = ModBlocks.HOARY_APPLE_CRATE != null ? ITEMS.registerSimpleBlockItem(ModBlocks.HOARY_APPLE_CRATE) : null;
    @Nullable
    public static final DeferredItem<BlockItem> ELDERBERRY_CRATE = ModBlocks.ELDERBERRY_CRATE != null ? ITEMS.registerSimpleBlockItem(ModBlocks.ELDERBERRY_CRATE) : null;
    @Nullable
    public static final DeferredItem<BlockItem> PASSION_FRUIT_CRATE = ModBlocks.PASSION_FRUIT_CRATE != null ? ITEMS.registerSimpleBlockItem(ModBlocks.PASSION_FRUIT_CRATE) : null;
    @Nullable
    public static final DeferredItem<BlockItem> TURNIP_CRATE = ModBlocks.TURNIP_CRATE != null ? ITEMS.registerSimpleBlockItem(ModBlocks.TURNIP_CRATE) : null;
    @Nullable
    public static final DeferredItem<BlockItem> GOOSE_EGG_CRATE = ModBlocks.GOOSE_EGG_CRATE != null ? ITEMS.registerSimpleBlockItem(ModBlocks.GOOSE_EGG_CRATE) : null;
    @Nullable
    public static final DeferredItem<BlockItem> WALNUT_SACK = ModBlocks.WALNUT_SACK != null ? ITEMS.registerSimpleBlockItem(ModBlocks.WALNUT_SACK) : null;
    @Nullable
    public static final DeferredItem<BlockItem> PINE_NUT_SACK = ModBlocks.PINE_NUT_SACK != null ? ITEMS.registerSimpleBlockItem(ModBlocks.PINE_NUT_SACK) : null;
    @Nullable
    public static final DeferredItem<BlockItem> BONE_MEAL_SACK = ModBlocks.BONE_MEAL_SACK != null ? ITEMS.registerSimpleBlockItem(ModBlocks.BONE_MEAL_SACK) : null;
    @Nullable
    public static final DeferredItem<BlockItem> PUFFBALL_MUSHROOM_CRATE = ModBlocks.PUFFBALL_MUSHROOM_CRATE != null ? ITEMS.registerSimpleBlockItem(ModBlocks.PUFFBALL_MUSHROOM_CRATE) : null;
    @Nullable
    public static final DeferredItem<Item> BEASTLY_TABLET = tablet("beastly");
    @Nullable
    public static final DeferredItem<Item> OTHERWORLDLY_TABLET = tablet("otherworldly");
    @Nullable
    public static final DeferredItem<Item> PULLING_TABLET = tablet("pulling");
    @Nullable
    public static final DeferredItem<Item> SILENT_TABLET = tablet("silent");

    static {
        if (PUFFBALL_MUSHROOM_CRATE != null) {
            ITEMS.addAlias(ResourceLocation.fromNamespaceAndPath("abundantdelight", "puffball_mushroom_crate"), PUFFBALL_MUSHROOM_CRATE.getId());
        }
    }

    public static final DeferredItem<BlockItem> CACAO_LOG = ITEMS.registerSimpleBlockItem(ModBlocks.CACAO_LOG);
    public static final DeferredItem<BlockItem> CACAO_WOOD = ITEMS.registerSimpleBlockItem(ModBlocks.CACAO_WOOD);
    public static final DeferredItem<BlockItem> STRIPPED_CACAO_LOG = ITEMS.registerSimpleBlockItem(ModBlocks.STRIPPED_CACAO_LOG);
    public static final DeferredItem<BlockItem> STRIPPED_CACAO_WOOD = ITEMS.registerSimpleBlockItem(ModBlocks.STRIPPED_CACAO_WOOD);
    public static final DeferredItem<BlockItem> CACAO_LEAVES = ITEMS.registerSimpleBlockItem(ModBlocks.CACAO_LEAVES);
    public static final DeferredItem<BlockItem> FLOWERING_CACAO_LEAVES = ITEMS.registerSimpleBlockItem(ModBlocks.FLOWERING_CACAO_LEAVES);
    public static final DeferredItem<BlockItem> CACAO_SAPLING = ITEMS.registerSimpleBlockItem(ModBlocks.CACAO_SAPLING);
    public static final DeferredItem<Item> CACAO_POD = ITEMS.registerSimpleItem("cacao_pod");
    public static final DeferredItem<BlockItem> PEAR_LOG = ITEMS.registerSimpleBlockItem(ModBlocks.PEAR_LOG);
    public static final DeferredItem<BlockItem> PEAR_WOOD = ITEMS.registerSimpleBlockItem(ModBlocks.PEAR_WOOD);
    public static final DeferredItem<BlockItem> STRIPPED_PEAR_LOG = ITEMS.registerSimpleBlockItem(ModBlocks.STRIPPED_PEAR_LOG);
    public static final DeferredItem<BlockItem> STRIPPED_PEAR_WOOD = ITEMS.registerSimpleBlockItem(ModBlocks.STRIPPED_PEAR_WOOD);
    public static final DeferredItem<BlockItem> PEAR_LEAVES = ITEMS.registerSimpleBlockItem(ModBlocks.PEAR_LEAVES);
    public static final DeferredItem<BlockItem> FLOWERING_PEAR_LEAVES = ITEMS.registerSimpleBlockItem(ModBlocks.FLOWERING_PEAR_LEAVES);
    public static final DeferredItem<BlockItem> PEAR_SAPLING = ITEMS.registerSimpleBlockItem(ModBlocks.PEAR_SAPLING);
    public static final DeferredItem<BlockItem> AVOCADO_LOG = ITEMS.registerSimpleBlockItem(ModBlocks.AVOCADO_LOG);
    public static final DeferredItem<BlockItem> AVOCADO_WOOD = ITEMS.registerSimpleBlockItem(ModBlocks.AVOCADO_WOOD);
    public static final DeferredItem<BlockItem> STRIPPED_AVOCADO_LOG = ITEMS.registerSimpleBlockItem(ModBlocks.STRIPPED_AVOCADO_LOG);
    public static final DeferredItem<BlockItem> STRIPPED_AVOCADO_WOOD = ITEMS.registerSimpleBlockItem(ModBlocks.STRIPPED_AVOCADO_WOOD);
    public static final DeferredItem<BlockItem> FLOWERING_AVOCADO_LEAVES = ITEMS.registerSimpleBlockItem(ModBlocks.FLOWERING_AVOCADO_LEAVES);
    public static final DeferredItem<BlockItem> BANANA_LOG = ITEMS.registerSimpleBlockItem(ModBlocks.BANANA_LOG);
    public static final DeferredItem<BlockItem> BANANA_WOOD = ITEMS.registerSimpleBlockItem(ModBlocks.BANANA_WOOD);
    public static final DeferredItem<BlockItem> STRIPPED_BANANA_LOG = ITEMS.registerSimpleBlockItem(ModBlocks.STRIPPED_BANANA_LOG);
    public static final DeferredItem<BlockItem> STRIPPED_BANANA_WOOD = ITEMS.registerSimpleBlockItem(ModBlocks.STRIPPED_BANANA_WOOD);
    public static final DeferredItem<BlockItem> BANANA_CROWN = ITEMS.registerSimpleBlockItem(ModBlocks.BANANA_CROWN);
    public static final DeferredItem<StandingAndWallBlockItem> BANANA_FROND = ITEMS.register("banana_frond",
            () -> new StandingAndWallBlockItem(ModBlocks.BANANA_FROND.get(), ModBlocks.WALL_BANANA_FROND.get(), new Item.Properties(), Direction.DOWN));
    public static final DeferredItem<BlockItem> BANANA_SAPLING = ITEMS.registerSimpleBlockItem(ModBlocks.BANANA_SAPLING);
    public static final DeferredItem<BlockItem> DEEPSILT = ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSILT);
    public static final DeferredItem<BlockItem> DRIED_DEEPSILT = ITEMS.registerSimpleBlockItem(ModBlocks.DRIED_DEEPSILT);
    public static final DeferredItem<BlockItem> CUT_DRIED_DEEPSILT = ITEMS.registerSimpleBlockItem(ModBlocks.CUT_DRIED_DEEPSILT);
    public static final DeferredItem<BlockItem> POLISHED_DRIED_DEEPSILT = ITEMS.registerSimpleBlockItem(ModBlocks.POLISHED_DRIED_DEEPSILT);
    public static final DeferredItem<BlockItem> CHISELED_DRIED_DEEPSILT = ITEMS.registerSimpleBlockItem(ModBlocks.CHISELED_DRIED_DEEPSILT);
    public static final DeferredItem<BlockItem> ALGAE = ITEMS.registerSimpleBlockItem(ModBlocks.ALGAE);
    public static final DeferredItem<BlockItem> ALGAL_SAND = ITEMS.registerSimpleBlockItem(ModBlocks.ALGAL_SAND);
    public static final DeferredItem<BlockItem> ALGAL_GRAVEL = ITEMS.registerSimpleBlockItem(ModBlocks.ALGAL_GRAVEL);
    public static final DeferredItem<BlockItem> ACHROMARINE = ITEMS.registerSimpleBlockItem(ModBlocks.ACHROMARINE);
    public static final DeferredItem<BlockItem> CHROMARINE = ITEMS.registerSimpleBlockItem(ModBlocks.CHROMARINE);
    public static final DeferredItem<BlockItem> BUDDING_PRISMARINE = ITEMS.registerSimpleBlockItem(ModBlocks.BUDDING_PRISMARINE);
    public static final DeferredItem<BlockItem> SMALL_PRISMARINE_BUD = ITEMS.registerSimpleBlockItem(ModBlocks.SMALL_PRISMARINE_BUD);
    public static final DeferredItem<BlockItem> MEDIUM_PRISMARINE_BUD = ITEMS.registerSimpleBlockItem(ModBlocks.MEDIUM_PRISMARINE_BUD);
    public static final DeferredItem<BlockItem> LARGE_PRISMARINE_BUD = ITEMS.registerSimpleBlockItem(ModBlocks.LARGE_PRISMARINE_BUD);
    public static final DeferredItem<BlockItem> PRISMARINE_CLUSTER = ITEMS.registerSimpleBlockItem(ModBlocks.PRISMARINE_CLUSTER);
    public static final DeferredItem<BlockItem> SULFIDE = ITEMS.registerSimpleBlockItem(ModBlocks.SULFIDE);
    public static final DeferredItem<BlockItem> SULFIDE_VENT = ITEMS.registerSimpleBlockItem(ModBlocks.SULFIDE_VENT);
    public static final DeferredItem<BlockItem> CALCITE_VENT = ITEMS.registerSimpleBlockItem(ModBlocks.CALCITE_VENT);
    public static final DeferredItem<BlockItem> THERMAL_CALCITE = ITEMS.registerSimpleBlockItem(ModBlocks.THERMAL_CALCITE);
    public static final DeferredItem<BlockItem> SMOLDERING_BASALT = ITEMS.registerSimpleBlockItem(ModBlocks.SMOLDERING_BASALT);
    public static final DeferredItem<BlockItem> TUBEWORM = ITEMS.registerSimpleBlockItem(ModBlocks.TUBEWORM);
    public static final DeferredItem<BlockItem> CHROMATIC_BRAMBLE = ITEMS.registerSimpleBlockItem(ModBlocks.CHROMATIC_BRAMBLE);
    public static final DeferredItem<BlockItem> TALL_CHROMATIC_BRAMBLE = ITEMS.registerSimpleBlockItem(ModBlocks.TALL_CHROMATIC_BRAMBLE);
    public static final DeferredItem<BlockItem> ACHROMATIC_BRAMBLE = ITEMS.registerSimpleBlockItem(ModBlocks.ACHROMATIC_BRAMBLE);
    public static final DeferredItem<BlockItem> TALL_ACHROMATIC_BRAMBLE = ITEMS.registerSimpleBlockItem(ModBlocks.TALL_ACHROMATIC_BRAMBLE);

    public static final DeferredItem<BlockItem> GLOWSTONE_BRICKS = ITEMS.registerSimpleBlockItem(ModBlocks.GLOWSTONE_BRICKS);
    public static final DeferredItem<BlockItem> GLOWSTONE_BRICK_STAIRS = ITEMS.registerSimpleBlockItem(ModBlocks.GLOWSTONE_BRICK_STAIRS);
    public static final DeferredItem<BlockItem> GLOWSTONE_BRICK_SLAB = ITEMS.registerSimpleBlockItem(ModBlocks.GLOWSTONE_BRICK_SLAB);
    public static final DeferredItem<BlockItem> GLOWSTONE_BRICK_WALL = ITEMS.registerSimpleBlockItem(ModBlocks.GLOWSTONE_BRICK_WALL);
    public static final DeferredItem<BlockItem> CHISELED_GLOWSTONE_BRICKS = ITEMS.registerSimpleBlockItem(ModBlocks.CHISELED_GLOWSTONE_BRICKS);
    public static final DeferredItem<BlockItem> POLISHED_GLOWSTONE_PILLAR = ITEMS.registerSimpleBlockItem(ModBlocks.POLISHED_GLOWSTONE_PILLAR);

    @Nullable
    public static final DeferredItem<Item> LUMINOUS_FUNGUS_COLONY = ModBlocks.LUMINOUS_FUNGUS_COLONY != null
            ? ITEMS.register("luminous_fungus_colony", () -> FarmersDelightCompat.createColonyItem(ModBlocks.LUMINOUS_FUNGUS_COLONY.get(), new Item.Properties())) : null;
    @Nullable
    public static final DeferredItem<BlockItem> POLISHED_GLOWSTONE_STAIRS = ModBlocks.POLISHED_GLOWSTONE_STAIRS != null
            ? ITEMS.registerSimpleBlockItem(ModBlocks.POLISHED_GLOWSTONE_STAIRS) : null;
    @Nullable
    public static final DeferredItem<BlockItem> POLISHED_GLOWSTONE_SLAB = ModBlocks.POLISHED_GLOWSTONE_SLAB != null
            ? ITEMS.registerSimpleBlockItem(ModBlocks.POLISHED_GLOWSTONE_SLAB) : null;
    @Nullable
    public static final DeferredItem<BlockItem> POLISHED_GLOWSTONE_WALL = ModBlocks.POLISHED_GLOWSTONE_WALL != null
            ? ITEMS.registerSimpleBlockItem(ModBlocks.POLISHED_GLOWSTONE_WALL) : null;

    @Nullable
    public static final DeferredItem<Item> TWISTED_SIGN = ModBlocks.TWISTED_SIGN != null
            ? ITEMS.register("twisted_sign", () -> new SignItem(new Item.Properties().stacksTo(16), ModBlocks.TWISTED_SIGN.get(), ModBlocks.TWISTED_WALL_SIGN.get()))
            : null;
    @Nullable
    public static final DeferredItem<Item> TWISTED_HANGING_SIGN = ModBlocks.TWISTED_HANGING_SIGN != null
            ? ITEMS.register("twisted_hanging_sign", () -> new HangingSignItem(ModBlocks.TWISTED_HANGING_SIGN.get(), ModBlocks.TWISTED_WALL_HANGING_SIGN.get(), new Item.Properties().stacksTo(16)))
            : null;
    @Nullable
    public static final DeferredItem<Item> TWISTED_BOAT = ArchitectsPaletteCompat.isLoaded()
            ? ITEMS.register("twisted_boat", () -> new BoatItem(false, ModBoatTypes.TWISTED.getValue(), new Item.Properties().stacksTo(1)))
            : null;
    @Nullable
    public static final DeferredItem<Item> TWISTED_CHEST_BOAT = ArchitectsPaletteCompat.isLoaded()
            ? ITEMS.register("twisted_chest_boat", () -> new BoatItem(true, ModBoatTypes.TWISTED.getValue(), new Item.Properties().stacksTo(1)))
            : null;

    static {
        if (TWISTED_BOAT != null && ModList.get().isLoaded("boatload")) {
            TWISTED_BOATLOAD_BOATS.addAll(TwistedBoats.register(ITEMS));
        }
    }

    public static final Map<DyeColor, DeferredItem<Item>> BALLOONS = new EnumMap<>(DyeColor.class);
    public static final DeferredItem<Item> BRONZE_MOVEMENT = ITEMS.registerSimpleItem("bronze_movement");
    public static final DeferredItem<Item> INCOMPLETE_BLAZE_CAKE = ITEMS.registerSimpleItem("incomplete_blaze_cake", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> INCOMPLETE_BRONZE_MOVEMENT = ITEMS.registerSimpleItem("incomplete_bronze_movement", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> POCKET_JUKEBOX = ITEMS.register("pocket_jukebox",
            () -> new PocketJukeboxItem(new Item.Properties().stacksTo(1)));
    public static final Map<DyeColor, DeferredItem<Item>> POCKET_JUKEBOXES = new EnumMap<>(DyeColor.class);
    public static final DeferredItem<Item> MUSIC_DISC_JYNWEYTHEK = ITEMS.registerSimpleItem("music_disc_jynweythek",
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "jynweythek"))));

    static {
        for (DyeColor color : DyeColor.values()) {
            POCKET_JUKEBOXES.put(color, ITEMS.register(color.getName() + "_pocket_jukebox",
                    () -> new PocketJukeboxItem(new Item.Properties().stacksTo(1))));
            BALLOONS.put(color, ITEMS.register(color.getName() + "_balloon",
                    () -> new BalloonItem(color, new Item.Properties().stacksTo(16))));
        }
    }

    @Nullable
    private static DeferredItem<Item> tablet(String name) {
        return ModList.get().isLoaded("modestmagic")
                ? ITEMS.register("enchantment_tablet_" + name, () -> new Item(new Item.Properties()
                .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)))
                : null;
    }

    @Nullable
    private static DeferredItem<Item> tideHook(String name) {
        return TideCompat.isLoaded()
                ? ITEMS.register(name, () -> TideCompat.createHookItem(new Item.Properties(), "item.spicedcider." + name + ".desc"))
                : null;
    }

    @Nullable
    private static DeferredItem<Item> optionalBlockItem(String name, @Nullable DeferredBlock<Block> block) {
        return block == null ? null : ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    @Nullable
    private static DeferredItem<Item> clayStatue(String name) {
        return ModList.get().isLoaded("nomansland")
                ? ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(16)))
                : null;
    }

    private static Map<MouldShape, DeferredItem<Item>> moulds(String pattern, boolean fired) {
        Map<MouldShape, DeferredItem<Item>> map = new EnumMap<>(MouldShape.class);
        for (MouldShape shape : MouldShape.values()) {
            String name = pattern.formatted(shape.getSerializedName());
            map.put(shape, ITEMS.register(name, () -> fired ? new BlockItem(ModBlocks.MOULDS.get(shape).get(), new Item.Properties().stacksTo(16)) : new Item(new Item.Properties().stacksTo(16))));
        }
        return map;
    }

    private static Map<String, ResourceLocation> sheetIngots() {
        Map<String, ResourceLocation> ingots = new LinkedHashMap<>();
        ingots.put("tin", ResourceLocation.fromNamespaceAndPath("caverns_and_chasms", "tin_ingot"));
        ingots.put("lead", ResourceLocation.fromNamespaceAndPath("modestmining", "lead_ingot"));
        ingots.put("rose_gold", ResourceLocation.fromNamespaceAndPath("oooh_pinky", "rose_gold_ingot"));
        ingots.put("silver", ResourceLocation.fromNamespaceAndPath("caverns_and_chasms", "silver_ingot"));
        ingots.put("netherite", ResourceLocation.withDefaultNamespace("netherite_ingot"));
        ingots.put("necromium", ResourceLocation.fromNamespaceAndPath("caverns_and_chasms", "necromium_ingot"));
        ingots.put("prismarite", ResourceLocation.fromNamespaceAndPath("modestmining", "prismarite_ingot"));
        ingots.put("valkyrium", ResourceLocation.fromNamespaceAndPath("modestmining", "valkyrium_ingot"));
        ingots.put("adamantite", ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "adamantite_ingot"));
        return ingots;
    }

    private static Map<StoneBeams.Entry, DeferredItem<Item>> stoneBeams() {
        Map<StoneBeams.Entry, DeferredItem<Item>> beams = new LinkedHashMap<>();
        if (!BeamsCompat.isLoaded()) return beams;
        for (StoneBeams.Entry entry : StoneBeams.load()) {
            beams.put(entry, ITEMS.register(entry.itemId(), () -> BeamsContent.stoneBeam(entry)));
        }
        return beams;
    }

    private static Map<String, DeferredItem<Item>> metalSheets() {
        Map<String, DeferredItem<Item>> sheets = new LinkedHashMap<>();
        SHEET_INGOTS.forEach((metal, ingot) -> {
            String mod = ingot.getNamespace();
            if (!mod.equals("minecraft") && !ModList.get().isLoaded(mod)) return;
            boolean fireResistant = metal.equals("netherite") || metal.equals("necromium");
            sheets.put(metal, ITEMS.register(metal + "_sheet",
                    () -> new Item(fireResistant ? new Item.Properties().fireResistant() : new Item.Properties())));
        });
        return sheets;
    }

    public static VehicleItem vehicle(VehicleKind kind) {
        return VEHICLES.get(kind).get("oak").get();
    }

    private static Map<VehicleKind, Map<String, DeferredItem<VehicleItem>>> vehicles() {
        Map<VehicleKind, Map<String, DeferredItem<VehicleItem>>> vehicles = new EnumMap<>(VehicleKind.class);
        for (VehicleKind kind : VehicleKind.values()) {
            Map<String, DeferredItem<VehicleItem>> woods = new LinkedHashMap<>();
            for (String wood : VehicleWoods.VANILLA) {
                String name = wood + "_" + kind.id;
                woods.put(wood, ITEMS.register(name, () -> new VehicleItem(kind, ResourceLocation.withDefaultNamespace(wood + "_planks"),
                        ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "textures/entity/vehicle/" + name + ".png"))));
            }
            vehicles.put(kind, woods);
        }
        return vehicles;
    }

    private static DeferredItem<Item> charm(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    }
}
