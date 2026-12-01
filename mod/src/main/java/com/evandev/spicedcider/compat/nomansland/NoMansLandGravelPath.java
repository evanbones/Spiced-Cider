package com.evandev.spicedcider.compat.nomansland;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class NoMansLandGravelPath {
    private static final ResourceLocation NML_GRAVEL_PATH = ResourceLocation.fromNamespaceAndPath("nomansland", "gravel_path");

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onToolModification(BlockEvent.BlockToolModificationEvent event) {
        if (event.getItemAbility() != ItemAbilities.SHOVEL_FLATTEN || !event.getState().is(Blocks.GRAVEL)) return;
        BlockState result = event.getFinalState();
        if (result == null || result.is(Blocks.GRAVEL)) return;
        Block path = BuiltInRegistries.BLOCK.getOptional(NML_GRAVEL_PATH).orElse(null);
        if (path != null && !result.is(path)) {
            event.setFinalState(path.defaultBlockState());
        }
    }
}
