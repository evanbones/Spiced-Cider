package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.entities.dungeonsmobs.Wildfire;
import com.evandev.spicedcider.entities.dungeonsmobs.Wraith;
import com.evandev.spicedcider.entities.pathfinder.PathfinderEntity;
import com.evandev.spicedcider.registry.ModEntityTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

public class DungeonsMobsEvents {

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntityTypes.WRAITH.get(), Wraith.createAttributes().build());
        event.put(ModEntityTypes.PATHFINDER.get(), PathfinderEntity.createAttributes().build());
        event.put(ModEntityTypes.WILDFIRE.get(), Wildfire.createAttributes().build());
    }

    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(ModEntityTypes.WRAITH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntityTypes.WILDFIRE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkAnyLightMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    public static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.SPAWN_EGGS) {
            return;
        }
        if (SpicedCiderConfig.feature("wildfires")) {
            insertEgg(event, ModEntityTypes.WILDFIRE.get(), Items.WITCH_SPAWN_EGG, true);
        }
        insertEgg(event, ModEntityTypes.PATHFINDER.get(), Items.WANDERING_TRADER_SPAWN_EGG, false);
        if (SpicedCiderConfig.feature("wraiths")) {
            insertEgg(event, ModEntityTypes.WRAITH.get(), Items.WOLF_SPAWN_EGG, false);
        }
    }

    private static void insertEgg(BuildCreativeModeTabContentsEvent event, EntityType<?> type, Item neighbour, boolean before) {
        SpawnEggItem egg = SpawnEggItem.byId(type);
        if (egg != null) {
            if (before) {
                event.insertBefore(new ItemStack(neighbour), new ItemStack(egg), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            } else {
                event.insertAfter(new ItemStack(neighbour), new ItemStack(egg), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            }
        }
    }
}
