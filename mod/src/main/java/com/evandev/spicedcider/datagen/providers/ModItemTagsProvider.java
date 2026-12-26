package com.evandev.spicedcider.datagen.providers;

import com.evandev.spicedcider.compat.nomansland.TrimmedPlankShapes;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModBuildingBlocks;
import com.evandev.spicedcider.registry.ModItems;
import com.evandev.spicedcider.registry.ModLeadBlocks;
import com.evandev.spicedcider.registry.ModPaleGardenBlocks;
import com.evandev.spicedcider.registry.ModFireBlocks;
import com.evandev.spicedcider.registry.ModTags;
import com.evandev.spicedcider.registry.ModTierItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModItemTagsProvider extends ItemTagsProvider {

    public ModItemTagsProvider(PackOutput pOutput, CompletableFuture<HolderLookup.Provider> pLookupProvider, CompletableFuture<TagLookup<Block>> pBlockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(pOutput, pLookupProvider, pBlockTags, SpicedCider.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        this.copy(ModTags.Blocks.GOLEM_HEADS, ModTags.Items.GOLEM_HEADS);
        Item leadChain = ModLeadBlocks.LEAD_CHAIN_ITEM.get();
        for (String[] chainTag : new String[][]{{"c", "chains"}, {"minecraft", "chains"}, {"connectiblechains", "hanging_chain_sources"},
                {"connectiblechains", "banner_chain_sources"}, {"connectiblechains", "glow_lights_chain_sources"}}) {
            this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath(chainTag[0], chainTag[1]))).add(leadChain);
        }
        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("minecraft", "bars"))).add(ModLeadBlocks.LEAD_BARS_ITEM.get());
        this.tag(ModTags.Items.TIDE_HOOKS)
                .addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "grappling_hook"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "sticky_grappling_hook"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "flux_hook"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "gold_hook"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "heavy_hook"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "light_hook"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "double_hook"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "adamantite_hook"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "prismarite_hook"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "featherlight_hook"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "necromium_hook"));

        ModBlockTagsProvider.bundledLogShapes("_stairs").forEach(id -> this.tag(ItemTags.WOODEN_STAIRS).addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, id)));
        for (String wood : TrimmedPlankShapes.WOODS) {
            this.tag(ItemTags.WOODEN_STAIRS).addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "trimmed_" + wood + "_stairs"));
            this.tag(ItemTags.WOODEN_SLABS).addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "trimmed_" + wood + "_slab"));
        }
        ModBlockTagsProvider.bundledLogShapes("_slab").forEach(id -> this.tag(ItemTags.WOODEN_SLABS).addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, id)));

        this.tag(Tags.Items.PUMPKINS_NORMAL).add(ModPaleGardenBlocks.PALE_PUMPKIN_ITEM.get());
        this.tag(Tags.Items.PUMPKINS_CARVED).add(ModPaleGardenBlocks.CARVED_PALE_PUMPKIN_ITEM.get());
        var jackItems = this.tag(Tags.Items.PUMPKINS_JACK_O_LANTERNS);
        ModPaleGardenBlocks.JACK_O_LANTERN_ITEMS.forEach(item -> jackItems.addOptional(item.getId()));
        this.tag(ItemTags.SMALL_FLOWERS).add(ModPaleGardenBlocks.PALE_ROSE_ITEM.get());
        this.tag(ModTags.Items.SULFUR_TORCHES).add(ModFireBlocks.SULFUR_TORCH_ITEM.get());
        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ladders"))).add(ModItems.BRONZE_LADDER.get());
        fireVariants();
        this.tag(ItemTags.SAPLINGS).add(ModItems.GLOAMWOOD_SAPLING.get());
        this.tag(ItemTags.SAPLINGS).add(ModItems.CACAO_SAPLING.get());
        this.tag(ItemTags.LEAVES).add(ModItems.CACAO_LEAVES.get());
        this.tag(ModTags.Items.CACAO_LOGS).add(ModItems.CACAO_LOG.get(), ModItems.CACAO_WOOD.get(), ModItems.STRIPPED_CACAO_LOG.get(), ModItems.STRIPPED_CACAO_WOOD.get());
        this.tag(ItemTags.LOGS_THAT_BURN).addTag(ModTags.Items.CACAO_LOGS);
        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("bountifulfares", "fruit_logs"))).addTag(ModTags.Items.CACAO_LOGS);
        this.tag(ItemTags.FLOWERS).add(ModItems.CACAO_LEAVES.get());
        this.tag(Tags.Items.STRIPPED_LOGS).add(ModItems.STRIPPED_CACAO_LOG.get());
        this.tag(Tags.Items.STRIPPED_WOODS).add(ModItems.STRIPPED_CACAO_WOOD.get());
        this.tag(ItemTags.LEAVES).add(ModItems.FLOWERING_CACAO_LEAVES.get());
        this.tag(ItemTags.FLOWERS).add(ModItems.FLOWERING_CACAO_LEAVES.get());

        this.tag(ItemTags.SAPLINGS).add(ModItems.PEAR_SAPLING.get());
        this.tag(ItemTags.LEAVES).add(ModItems.PEAR_LEAVES.get(), ModItems.FLOWERING_PEAR_LEAVES.get());
        this.tag(ItemTags.FLOWERS).add(ModItems.FLOWERING_PEAR_LEAVES.get());
        this.tag(ModTags.Items.PEAR_LOGS).add(ModItems.PEAR_LOG.get(), ModItems.PEAR_WOOD.get(), ModItems.STRIPPED_PEAR_LOG.get(), ModItems.STRIPPED_PEAR_WOOD.get());
        this.tag(ItemTags.LOGS_THAT_BURN).addTag(ModTags.Items.PEAR_LOGS);
        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("bountifulfares", "fruit_logs"))).addTag(ModTags.Items.PEAR_LOGS);
        this.tag(Tags.Items.STRIPPED_LOGS).add(ModItems.STRIPPED_PEAR_LOG.get());
        this.tag(Tags.Items.STRIPPED_WOODS).add(ModItems.STRIPPED_PEAR_WOOD.get());

        this.tag(ItemTags.LEAVES).add(ModItems.FLOWERING_AVOCADO_LEAVES.get());
        this.tag(ItemTags.FLOWERS).add(ModItems.FLOWERING_AVOCADO_LEAVES.get());
        this.tag(ModTags.Items.AVOCADO_LOGS).add(ModItems.AVOCADO_LOG.get(), ModItems.AVOCADO_WOOD.get(), ModItems.STRIPPED_AVOCADO_LOG.get(), ModItems.STRIPPED_AVOCADO_WOOD.get());
        this.tag(ItemTags.LOGS_THAT_BURN).addTag(ModTags.Items.AVOCADO_LOGS);
        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("bountifulfares", "fruit_logs"))).addTag(ModTags.Items.AVOCADO_LOGS);
        this.tag(Tags.Items.STRIPPED_LOGS).add(ModItems.STRIPPED_AVOCADO_LOG.get());
        this.tag(Tags.Items.STRIPPED_WOODS).add(ModItems.STRIPPED_AVOCADO_WOOD.get());
        this.tag(ItemTags.SAPLINGS).add(ModItems.BANANA_SAPLING.get());
        this.tag(ModTags.Items.BANANA_LOGS).add(ModItems.BANANA_LOG.get(), ModItems.BANANA_WOOD.get(), ModItems.STRIPPED_BANANA_LOG.get(), ModItems.STRIPPED_BANANA_WOOD.get());
        this.tag(ItemTags.LOGS_THAT_BURN).addTag(ModTags.Items.BANANA_LOGS);
        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("bountifulfares", "fruit_logs"))).addTag(ModTags.Items.BANANA_LOGS);
        this.tag(Tags.Items.STRIPPED_LOGS).add(ModItems.STRIPPED_BANANA_LOG.get());
        this.tag(Tags.Items.STRIPPED_WOODS).add(ModItems.STRIPPED_BANANA_WOOD.get());
        this.tag(ItemTags.SAND).add(ModItems.DEEPSILT.get());

        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("tide", "fishing_rods")))
                .addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "adamantite_fishing_rod"));

        this.tag(Tags.Items.TOOLS)
                .add(ModItems.FIRE_STRIKER.get());
        this.tag(ItemTags.CREEPER_IGNITERS)
                .add(ModItems.FIRE_STRIKER.get());

        this.tag(Tags.Items.TOOLS_BOW)
                .add(ModItems.CRUDE_BOW.get());
        this.tag(ItemTags.BOW_ENCHANTABLE)
                .add(ModItems.CRUDE_BOW.get(), ModItems.MUSKET.get());
        this.tag(ItemTags.DURABILITY_ENCHANTABLE)
                .add(ModItems.CRUDE_BOW.get(), ModItems.MUSKET.get());
        this.tag(ModTags.Items.MUSKET_AMMO)
                .add(ModItems.LEAD_CARTRIDGE.get(), ModItems.SILVER_CARTRIDGE.get(), ModItems.RUBBER_CARTRIDGE.get());

        this.tag(ItemTags.SWORDS)
                .add(ModItems.PIGLIN_BROADSWORD.get());
        this.tag(ItemTags.AXES)
                .add(ModItems.PIGLIN_BATTLEAXE.get());
        this.tag(ItemTags.PIGLIN_LOVED)
                .add(ModItems.PIGLIN_BROADSWORD.get(), ModItems.PIGLIN_BATTLEAXE.get());
        this.tag(externalTag("quark", "counts_as_weapon_for_gold_tools_have_fortune"))
                .add(ModItems.PIGLIN_BROADSWORD.get());

        this.tag(Tags.Items.TOOLS)
                .add(ModItems.INFERNITE_CLEAVER.get());
        this.tag(Tags.Items.MELEE_WEAPON_TOOLS)
                .add(ModItems.INFERNITE_CLEAVER.get());
        this.tag(ItemTags.SWORD_ENCHANTABLE)
                .add(ModItems.INFERNITE_CLEAVER.get());
        this.tag(ItemTags.SHARP_WEAPON_ENCHANTABLE)
                .add(ModItems.INFERNITE_CLEAVER.get());
        this.tag(ItemTags.WEAPON_ENCHANTABLE)
                .add(ModItems.INFERNITE_CLEAVER.get());
        this.tag(ItemTags.FIRE_ASPECT_ENCHANTABLE)
                .add(ModItems.INFERNITE_CLEAVER.get());
        this.tag(ItemTags.DURABILITY_ENCHANTABLE)
                .add(ModItems.INFERNITE_CLEAVER.get())
                .add(ModItems.MISCHIEF_HELMET.get())
                .add(ModItems.MINING_HELMET.get())
                .add(ModItems.PAN.get())
                .add(ModItems.MISCHIEF_CHESTPLATE.get())
                .add(ModItems.MISCHIEF_LEGGINGS.get())
                .add(ModItems.MISCHIEF_BOOTS.get());
        this.tag(ItemTags.VANISHING_ENCHANTABLE)
                .add(ModItems.INFERNITE_CLEAVER.get())
                .add(ModItems.MISCHIEF_HELMET.get())
                .add(ModItems.MINING_HELMET.get())
                .add(ModItems.MISCHIEF_CHESTPLATE.get())
                .add(ModItems.MISCHIEF_LEGGINGS.get())
                .add(ModItems.MISCHIEF_BOOTS.get());

        this.tag(Tags.Items.ARMORS)
                .add(ModItems.MISCHIEF_HELMET.get())
                .add(ModItems.MINING_HELMET.get())
                .add(ModItems.MISCHIEF_CHESTPLATE.get())
                .add(ModItems.MISCHIEF_LEGGINGS.get())
                .add(ModItems.MISCHIEF_BOOTS.get());
        this.tag(ItemTags.ARMOR_ENCHANTABLE)
                .add(ModItems.MISCHIEF_HELMET.get())
                .add(ModItems.MINING_HELMET.get())
                .add(ModItems.MISCHIEF_CHESTPLATE.get())
                .add(ModItems.MISCHIEF_LEGGINGS.get())
                .add(ModItems.MISCHIEF_BOOTS.get());
        this.tag(ItemTags.EQUIPPABLE_ENCHANTABLE)
                .add(ModItems.MISCHIEF_HELMET.get())
                .add(ModItems.MINING_HELMET.get())
                .add(ModItems.MISCHIEF_CHESTPLATE.get())
                .add(ModItems.MISCHIEF_LEGGINGS.get())
                .add(ModItems.MISCHIEF_BOOTS.get());
        this.tag(ItemTags.HEAD_ARMOR)
                .add(ModItems.MISCHIEF_HELMET.get())
                .add(ModItems.MINING_HELMET.get());
        this.tag(ItemTags.CHEST_ARMOR)
                .add(ModItems.MISCHIEF_CHESTPLATE.get());
        this.tag(ItemTags.LEG_ARMOR)
                .add(ModItems.MISCHIEF_LEGGINGS.get());
        this.tag(ItemTags.FOOT_ARMOR)
                .add(ModItems.MISCHIEF_BOOTS.get());
        this.tag(ItemTags.HEAD_ARMOR_ENCHANTABLE)
                .add(ModItems.MISCHIEF_HELMET.get())
                .add(ModItems.MINING_HELMET.get());
        this.tag(ItemTags.CHEST_ARMOR_ENCHANTABLE)
                .add(ModItems.MISCHIEF_CHESTPLATE.get());
        this.tag(ItemTags.LEG_ARMOR_ENCHANTABLE)
                .add(ModItems.MISCHIEF_LEGGINGS.get());
        this.tag(ItemTags.FOOT_ARMOR_ENCHANTABLE)
                .add(ModItems.MISCHIEF_BOOTS.get());

        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ingots")))
                .add(ModItems.CAST_IRON_INGOT.get());
        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ingots/cast_iron")))
                .add(ModItems.CAST_IRON_INGOT.get());

        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "nuggets")))
                .add(ModItems.CAST_IRON_NUGGET.get());
        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "nuggets/cast_iron")))
                .add(ModItems.CAST_IRON_NUGGET.get());

        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks")))
                .add(ModItems.CAST_IRON_BLOCK.get())
                .add(ModItems.TALLOW_BLOCK.get())
                .add(ModItems.WORM_CRATE.get(), ModItems.GOLDEN_WORM_CRATE.get());
        ModBlockTagsProvider.CRATES.forEach((content, crate) -> {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, crate);
            this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks"))).addOptional(id);
            this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/" + content))).addOptional(id);
        });
        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/worm")))
                .add(ModItems.WORM_CRATE.get());
        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/golden_worm")))
                .add(ModItems.GOLDEN_WORM_CRATE.get());
        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/tallow")))
                .add(ModItems.TALLOW_BLOCK.get());

        this.tag(ModTags.Items.WAX_OR_TALLOW)
                .add(Items.HONEYCOMB)
                .add(ModItems.TALLOW.get());
        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "cooking_oil")))
                .add(ModItems.TALLOW.get());
        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/cast_iron")))
                .add(ModItems.CAST_IRON_BLOCK.get());

        this.tag(ItemTags.STAIRS).add(ModItems.GLOWSTONE_BRICK_STAIRS.get());
        this.tag(ItemTags.SLABS).add(ModItems.GLOWSTONE_BRICK_SLAB.get());
        this.tag(ItemTags.WALLS).add(ModItems.GLOWSTONE_BRICK_WALL.get());
        if (ModItems.POLISHED_GLOWSTONE_STAIRS != null) {
            this.tag(ItemTags.STAIRS).addOptional(ModItems.POLISHED_GLOWSTONE_STAIRS.getId());
            this.tag(ItemTags.SLABS).addOptional(ModItems.POLISHED_GLOWSTONE_SLAB.getId());
            this.tag(ItemTags.WALLS).addOptional(ModItems.POLISHED_GLOWSTONE_WALL.getId());
        }
        for (ModBuildingBlocks.Def def : ModBuildingBlocks.DEFS) {
            switch (def.kind()) {
                case STAIRS -> this.tag(ItemTags.STAIRS).addOptional(def.location());
                case SLAB -> this.tag(ItemTags.SLABS).addOptional(def.location());
                case WALL -> this.tag(ItemTags.WALLS).addOptional(def.location());
                default -> {
                }
            }
        }
        if (ModItems.TWISTED_SIGN != null) {
            this.tag(ItemTags.SIGNS).addOptional(ModItems.TWISTED_SIGN.getId());
            this.tag(ItemTags.HANGING_SIGNS).addOptional(ModItems.TWISTED_HANGING_SIGN.getId());
            this.tag(ItemTags.BOATS).addOptional(ModItems.TWISTED_BOAT.getId());
            this.tag(ItemTags.CHEST_BOATS).addOptional(ModItems.TWISTED_CHEST_BOAT.getId());
        }
        ResourceLocation luminousBoat = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "luminous_boat");
        ResourceLocation luminousChestBoat = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "luminous_chest_boat");
        ResourceLocation luminousFurnaceBoat = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "luminous_furnace_boat");
        ResourceLocation largeLuminousBoat = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "large_luminous_boat");
        this.tag(ItemTags.BOATS).addOptional(luminousBoat);
        this.tag(ItemTags.CHEST_BOATS).addOptional(luminousChestBoat);
        this.tag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("boatload", "furnace_boats"))).addOptional(luminousFurnaceBoat)
                .addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "twisted_furnace_boat"));
        this.tag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("boatload", "large_boats"))).addOptional(largeLuminousBoat)
                .addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "large_twisted_boat"));
        this.tag(ItemTags.NON_FLAMMABLE_WOOD).addOptional(luminousBoat).addOptional(luminousChestBoat).addOptional(luminousFurnaceBoat).addOptional(largeLuminousBoat);
        ResourceLocation powderyRaft = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "powdery_raft");
        ResourceLocation powderyChestRaft = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "powdery_chest_raft");
        ResourceLocation powderyFurnaceRaft = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "powdery_furnace_raft");
        ResourceLocation widePowderyRaft = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "wide_powdery_raft");
        this.tag(ItemTags.BOATS).addOptional(powderyRaft);
        this.tag(ItemTags.CHEST_BOATS).addOptional(powderyChestRaft);
        this.tag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("boatload", "furnace_boats"))).addOptional(powderyFurnaceRaft);
        this.tag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("boatload", "large_boats"))).addOptional(widePowderyRaft);
        this.tag(ItemTags.NON_FLAMMABLE_WOOD).addOptional(powderyRaft).addOptional(powderyChestRaft).addOptional(powderyFurnaceRaft).addOptional(widePowderyRaft);
        ModItems.BALLOONS.forEach((color, item) -> {
            this.tag(ModTags.Items.BALLOONS).add(item.get());
            this.tag(Tags.Items.DYED).add(item.get());
            this.tag(color.getDyedTag()).add(item.get());
        });

        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "plates")))
                .add(ModItems.CAST_IRON_SHEET.get());
        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "plates/cast_iron")))
                .add(ModItems.CAST_IRON_SHEET.get());
        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "plates"))).add(ModItems.DIAMOND_PLATING.get());
        this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "plates/diamond"))).add(ModItems.DIAMOND_PLATING.get());
        ModItems.SHEET_INGOTS.keySet().forEach(metal -> {
            ResourceLocation sheet = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, metal + "_sheet");
            this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "plates"))).addOptional(sheet);
            this.tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "plates/" + metal))).addOptional(sheet);
        });

        ResourceLocation mintSeeds = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "mint_seeds");
        for (String tag : List.of("c:seeds", "c:seeds/mint", "minecraft:chicken_food", "minecraft:parrot_food", "quark:seed_pouch_holdable")) {
            this.tag(ItemTags.create(ResourceLocation.parse(tag))).addOptional(mintSeeds);
        }

        addTierItemTags();
    }

    private void addTierItemTags() {
        Item[] hammers = ModTierItems.HAMMERS.stream().map(DeferredItem::get).toArray(Item[]::new);
        Item lance = ModTierItems.VALKYRIUM_LANCE.get();
        Item steelShield = ModTierItems.STEEL_SHIELD.get();

        for (TagKey<Item> tag : List.of(externalTag("manual_labour", "hammers"), externalTag("c", "tools/hammer"),
                ItemTags.CLUSTER_MAX_HARVESTABLES, ItemTags.MINING_ENCHANTABLE, ItemTags.MINING_LOOT_ENCHANTABLE)) {
            this.tag(tag).add(hammers);
        }
        this.tag(Tags.Items.MINING_TOOL_TOOLS).add(hammers);
        this.tag(Tags.Items.TOOLS).add(hammers);

        this.tag(externalTag("minecraft", "spears")).add(lance);
        this.tag(externalTag("minecraft", "lunge_enchantable")).add(lance);
        this.tag(Tags.Items.TOOLS_SPEAR).add(lance);
        this.tag(Tags.Items.MELEE_WEAPON_TOOLS).add(lance);
        for (TagKey<Item> tag : List.of(ItemTags.SWORD_ENCHANTABLE, ItemTags.SHARP_WEAPON_ENCHANTABLE,
                ItemTags.WEAPON_ENCHANTABLE, ItemTags.FIRE_ASPECT_ENCHANTABLE)) {
            this.tag(tag).add(lance);
        }

        this.tag(ItemTags.SWORDS).add(ModTierItems.BRONZE_HALBERD.get());
        this.tag(Tags.Items.MELEE_WEAPON_TOOLS).add(ModTierItems.BRONZE_HALBERD.get());
        this.tag(ItemTags.DURABILITY_ENCHANTABLE).addOptional(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "handcannon"));

        this.tag(Tags.Items.TOOLS_SHIELD).add(steelShield);

        this.tag(ItemTags.DURABILITY_ENCHANTABLE).add(hammers).add(lance, steelShield);

        this.tag(ItemTags.TRIM_MATERIALS).add(ModItems.CAST_IRON_INGOT.get());
        for (String material : List.of("alloyed:bronze_ingot", "alloyed:steel_ingot", "oooh_pinky:rose_gold_ingot",
                "modestmining:lead_ingot", "modestmining:prismarite_ingot",
                "modestmining:valkyrium_ingot", "spelunkery:cinnabar", "modestmining:pearl")) {
            this.tag(ItemTags.TRIM_MATERIALS).addOptional(ResourceLocation.parse(material));
        }
        ModTierItems.ITEMS.getEntries().stream()
                .filter(holder -> holder.getId().getPath().startsWith("rose_gold_"))
                .forEach(holder -> this.tag(ItemTags.PIGLIN_LOVED).add(holder.get()));
    }

    private static TagKey<Item> externalTag(String namespace, String path) {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath(namespace, path));
    }

    private void fireVariants() {
        optional(ItemTags.CANDLES, "sulfur_candle", "glowlight_candle");
        optional(Tags.Items.PUMPKINS_JACK_O_LANTERNS, "large_sulfur_jack_o_lantern_slice");
        optional(ItemTags.create(ResourceLocation.fromNamespaceAndPath("supplementaries", "sconces")), "sconce_sulfur");
        optional(ItemTags.create(ResourceLocation.fromNamespaceAndPath("supplementaries", "candle_holders")),
                "candle_holder_sulfur", "candle_holder_glowlight", "gold_candle_holder_sulfur", "gold_candle_holder_glowlight");
    }

    private void optional(TagKey<Item> tag, String... ids) {
        var builder = this.tag(tag);
        for (String id : ids) builder.addOptional(ResourceLocation.fromNamespaceAndPath("spicedcider", id));
    }
}
