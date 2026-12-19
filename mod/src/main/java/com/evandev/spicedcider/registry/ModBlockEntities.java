package com.evandev.spicedcider.registry;

import com.evandev.spicedcider.content.wallpaper.WallpaperBlockEntity;
import com.evandev.spicedcider.content.wallpaper.Wallpapers;
import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.vanillabackport.StrippedCreakingHeartBlockEntity;
import com.evandev.spicedcider.content.block.entity.GraveBlockEntity;
import com.evandev.spicedcider.content.block.entity.TanningRackBlockEntity;
import com.evandev.spicedcider.content.block.entity.TubewormBlockEntity;
import com.evandev.spicedcider.content.block.sluice.SluiceGrateBlockEntity;
import com.evandev.spicedcider.content.casting.CrucibleBlockEntity;
import com.evandev.spicedcider.content.casting.MouldBlockEntity;
import com.evandev.spicedcider.content.casting.smeltery.SmelteryBlockEntity;
import com.evandev.spicedcider.content.casting.smeltery.SmelteryPartBlockEntity;
import com.evandev.spicedcider.content.drawer.DrawerDistributorBlockEntity;
import com.evandev.spicedcider.content.drawer.ItemDrawerBlockEntity;
import com.evandev.spicedcider.content.fishtrap.FishTrapBlockEntity;
import com.evandev.spicedcider.content.roe.FishRoes;
import com.evandev.spicedcider.content.roe.RoeBlockEntity;
import com.evandev.spicedcider.content.block.geyser.GeyserBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, SpicedCider.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TubewormBlockEntity>> TUBEWORM = BLOCK_ENTITIES.register("tubeworm",
            () -> BlockEntityType.Builder.of(TubewormBlockEntity::new, ModBlocks.TUBEWORM.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WallpaperBlockEntity>> WALLPAPER = BLOCK_ENTITIES.register("wallpaper",
            () -> BlockEntityType.Builder.of(WallpaperBlockEntity::new, Wallpapers.WALLPAPER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GraveBlockEntity>> GRAVE = BLOCK_ENTITIES.register("grave",
            () -> BlockEntityType.Builder.of(GraveBlockEntity::new, ModBlocks.GRAVE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrucibleBlockEntity>> CRUCIBLE = BLOCK_ENTITIES.register("crucible",
            () -> BlockEntityType.Builder.of(CrucibleBlockEntity::new, ModBlocks.CRUCIBLE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MouldBlockEntity>> MOULD = BLOCK_ENTITIES.register("mould",
            () -> BlockEntityType.Builder.of(MouldBlockEntity::new, ModBlocks.MOULDS.values().stream().map(block -> (Block) block.get()).toArray(Block[]::new)).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SmelteryBlockEntity>> SMELTERY = BLOCK_ENTITIES.register("smeltery",
            () -> BlockEntityType.Builder.of(SmelteryBlockEntity::new, ModBlocks.SMELTERY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SmelteryPartBlockEntity>> SMELTERY_PART = BLOCK_ENTITIES.register("smeltery_part",
            () -> BlockEntityType.Builder.of(SmelteryPartBlockEntity::new, ModBlocks.SMELTERY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RoeBlockEntity>> ROE = BLOCK_ENTITIES.register("roe",
            () -> BlockEntityType.Builder.of(RoeBlockEntity::new, FishRoes.blocks()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FishTrapBlockEntity>> FISH_TRAP = BLOCK_ENTITIES.register("fish_trap",
            () -> BlockEntityType.Builder.of(FishTrapBlockEntity::new, ModBlocks.FISH_TRAP.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SluiceGrateBlockEntity>> SLUICE_GRATE = BLOCK_ENTITIES.register("sluice_grate",
            () -> BlockEntityType.Builder.of(SluiceGrateBlockEntity::new, ModBlocks.SLUICE_GRATE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StrippedCreakingHeartBlockEntity>> STRIPPED_CREAKING_HEART = ModBlocks.STRIPPED_CREAKING_HEART != null
            ? BLOCK_ENTITIES.register("stripped_creaking_heart", () -> BlockEntityType.Builder.of(StrippedCreakingHeartBlockEntity::new, ModBlocks.STRIPPED_CREAKING_HEART.get()).build(null))
            : null;

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TanningRackBlockEntity>> TANNING_RACK = BLOCK_ENTITIES.register("tanning_rack",
            () -> BlockEntityType.Builder.of(TanningRackBlockEntity::new, ModBlocks.TANNING_RACK.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ItemDrawerBlockEntity>> ITEM_DRAWER = BLOCK_ENTITIES.register("item_drawer",
            () -> BlockEntityType.Builder.of(ItemDrawerBlockEntity::new, ModBlocks.ITEM_DRAWER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DrawerDistributorBlockEntity>> ITEM_DRAWER_DISTRIBUTOR = BLOCK_ENTITIES.register("item_drawer_distributor",
            () -> BlockEntityType.Builder.of(DrawerDistributorBlockEntity::new, ModBlocks.ITEM_DRAWER_DISTRIBUTOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GeyserBlockEntity>> GEYSER = BLOCK_ENTITIES.register("geyser",
            () -> BlockEntityType.Builder.of(GeyserBlockEntity::new, ModBlocks.THERMAL_CALCITE.get(), ModBlocks.SMOLDERING_BASALT.get()).build(null));
}
