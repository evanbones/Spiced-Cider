package com.evandev.spicedcider.compat.create;

import com.evandev.spicedcider.compat.create.oven.BrickOvenBlock;
import com.evandev.spicedcider.compat.create.oven.BrickOvenBlockEntity;
import com.evandev.spicedcider.compat.create.oven.BrickOvenMenu;
import com.evandev.spicedcider.compat.create.silo.TinSiloBlock;
import com.evandev.spicedcider.compat.create.silo.TinSiloItem;
import com.evandev.spicedcider.content.multiblock.CuboidBlock;
import com.evandev.spicedcider.content.multiblock.CuboidBlockItem;
import com.evandev.spicedcider.registry.ModBlockEntities;
import com.evandev.spicedcider.registry.ModBlocks;
import com.evandev.spicedcider.registry.ModItems;
import com.evandev.spicedcider.registry.ModMenuTypes;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

public class CreateMultiblocks {
    public static DeferredBlock<TinSiloBlock> SILO;
    public static DeferredItem<TinSiloItem> SILO_ITEM;
    public static DeferredHolder<BlockEntityType<?>, BlockEntityType<TinSiloBlock.Entity>> SILO_ENTITY;
    public static DeferredBlock<BrickOvenBlock> OVEN;
    public static DeferredItem<CuboidBlockItem> OVEN_ITEM;
    public static DeferredHolder<BlockEntityType<?>, BlockEntityType<BrickOvenBlockEntity>> OVEN_ENTITY;
    public static DeferredHolder<MenuType<?>, MenuType<BrickOvenMenu>> OVEN_MENU;

    public static void register(IEventBus modBus) {
        SILO = ModBlocks.BLOCKS.register("tin_silo", () -> new TinSiloBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.NETHERITE_BLOCK)));
        SILO_ITEM = ModItems.ITEMS.register("tin_silo", () -> new TinSiloItem(SILO.get(), new Item.Properties()));
        SILO_ENTITY = ModBlockEntities.BLOCK_ENTITIES.register("tin_silo",
                () -> BlockEntityType.Builder.<TinSiloBlock.Entity>of((pos, state) -> new TinSiloBlock.Entity(SILO_ENTITY.get(), pos, state), SILO.get()).build(null));
        if (ModList.get().isLoaded("culturaldelights") || ModList.get().isLoaded("clayworks")) {
            OVEN = ModBlocks.BLOCKS.register("brick_oven", () -> new BrickOvenBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED).strength(3.5F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)
                    .pushReaction(PushReaction.BLOCK).lightLevel(CuboidBlock::lightLevel)));
            OVEN_ITEM = ModItems.ITEMS.register("brick_oven", () -> new CuboidBlockItem(OVEN.get(), new Item.Properties()));
            OVEN_ENTITY = ModBlockEntities.BLOCK_ENTITIES.register("brick_oven",
                    () -> BlockEntityType.Builder.<BrickOvenBlockEntity>of((pos, state) -> new BrickOvenBlockEntity(OVEN_ENTITY.get(), pos, state), OVEN.get()).build(null));
            OVEN_MENU = ModMenuTypes.MENU_TYPES.register("brick_oven", () -> IMenuTypeExtension.create(BrickOvenMenu::new));
        }
        modBus.addListener(CreateMultiblocks::registerCapabilities);
        modBus.addListener(CreateMultiblocks::addToTabs);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SILO_ENTITY.get(), (silo, side) -> silo.getItemHandler());
        if (OVEN_ENTITY != null) event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, OVEN_ENTITY.get(), BrickOvenBlockEntity::hatch);
    }

    public static void commonSetup() {
        MountedItemStorageType<?> vault = MountedItemStorageType.REGISTRY.get(BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("create", "item_vault")));
        if (vault != null) MountedItemStorageType.REGISTRY.register(SILO.get(), vault);
    }

    private static void addToTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.FUNCTIONAL_BLOCKS) return;
        CreativeModeTab.TabVisibility visibility = CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS;
        event.accept(SILO_ITEM.get(), visibility);
        if (OVEN_ITEM != null) event.accept(OVEN_ITEM.get(), visibility);
    }
}
