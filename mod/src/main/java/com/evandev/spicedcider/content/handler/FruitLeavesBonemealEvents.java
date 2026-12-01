package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class FruitLeavesBonemealEvents {
    private static final ResourceLocation AVOCADO_LEAVES = ResourceLocation.fromNamespaceAndPath("culturaldelights", "avocado_leaves");

    @SubscribeEvent
    public static void onBonemeal(BonemealEvent event) {
        if (event.isValidBonemealTarget() || !BuiltInRegistries.BLOCK.getKey(event.getState().getBlock()).equals(AVOCADO_LEAVES)) return;
        Level level = event.getLevel();
        BlockPos below = event.getPos().below();
        BlockState fruit = ModBlocks.HANGING_AVOCADO.get().defaultBlockState();
        if (!level.getBlockState(below).isAir() || !fruit.canSurvive(level, below)) return;
        if (!level.isClientSide) {
            level.setBlock(below, fruit, 3);
            event.getStack().shrink(1);
        }
        event.setSuccessful(true);
    }
}
