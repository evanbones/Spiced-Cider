package com.evandev.spicedcider.compat.echochest;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.mixin.minecraft.BlockBehaviourSoundTypeAccessor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class EchoChestSound {
    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        if (!ModList.get().isLoaded("echochest")) return;
        event.enqueueWork(() -> {
            Block chest = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("echochest", "echo_chest"));
            if (chest != Blocks.AIR) ((BlockBehaviourSoundTypeAccessor) chest).spicedcider$setSoundType(SoundType.DEEPSLATE);
        });
    }
}
