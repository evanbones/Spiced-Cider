package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.snowrealmagic.SnowContainedState;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class SnowyPlantHarvestEvents {

    @SubscribeEvent
    public static void onHarvestCheck(PlayerEvent.HarvestCheck event) {
        if (event.canHarvest() || event.getLevel() == null || event.getPos() == null) return;
        BlockState state = event.getTargetBlock();
        BlockState contained = SnowContainedState.unwrap(event.getLevel(), event.getPos(), state);
        if (contained == state) return;
        if (!contained.requiresCorrectToolForDrops() || event.getEntity().getMainHandItem().isCorrectToolForDrops(contained)) {
            event.setCanHarvest(true);
        }
    }
}
