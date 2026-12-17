package com.evandev.spicedcider.compat.nomansland;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.mixin.minecraft.BlockStateMapColorAccessor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

import java.util.List;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class SiltMapColor {
    private static final List<String> SILT = List.of("silt", "coarse_silt", "silt_path");

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        if (!ModList.get().isLoaded("nomansland")) return;
        event.enqueueWork(() -> {
            for (String path : SILT) {
                Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("nomansland", path));
                if (block == Blocks.AIR) continue;
                for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                    ((BlockStateMapColorAccessor) state).spicedcider$setMapColor(MapColor.TERRACOTTA_LIGHT_GRAY);
                }
            }
        });
    }
}
