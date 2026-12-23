package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.mixin.minecraft.CarvedPumpkinBlockInvoker;
import com.evandev.spicedcider.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class GolemHeadEvents {

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof Level level) || level.isClientSide()) return;
        BlockState placed = event.getPlacedBlock();
        if (placed.getBlock() instanceof CarvedPumpkinBlock || !placed.is(ModTags.Blocks.GOLEM_HEADS)) return;
        BlockPos pos = event.getPos();
        if (level.getBlockState(pos) != placed) return;
        ((CarvedPumpkinBlockInvoker) Blocks.CARVED_PUMPKIN).spicedcider$trySpawnGolem(level, pos);
    }
}
