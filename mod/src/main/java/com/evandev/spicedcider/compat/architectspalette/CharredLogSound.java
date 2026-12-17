package com.evandev.spicedcider.compat.architectspalette;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.mixin.minecraft.BlockBehaviourSoundTypeAccessor;
import com.teamabnormals.caverns_and_chasms.core.registry.CCSoundEvents.CCSoundTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class CharredLogSound {
    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        if (!ModList.get().isLoaded("architects_palette") || !ModList.get().isLoaded("caverns_and_chasms")) return;
        event.enqueueWork(Sound::apply);
    }

    private static class Sound {
        private static void apply() {
            Block charredLog = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("architects_palette", "charcoal_block"));
            if (charredLog == Blocks.AIR) return;
            ((BlockBehaviourSoundTypeAccessor) charredLog).spicedcider$setSoundType(CCSoundTypes.CHARCOAL);
        }
    }
}
