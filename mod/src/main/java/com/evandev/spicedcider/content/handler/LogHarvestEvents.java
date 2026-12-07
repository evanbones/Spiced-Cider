package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class LogHarvestEvents {

    @SubscribeEvent
    public static void onHarvestCheck(PlayerEvent.HarvestCheck event) {
        if (SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.logsNeedAxe, false)
                && event.getTargetBlock().is(ModTags.Blocks.NEEDS_AXE_TO_HARVEST)
                && !canHarvest(event.getEntity().getMainHandItem(), event.getTargetBlock())) {
            event.setCanHarvest(false);
        }
    }

    private static boolean canHarvest(ItemStack tool, BlockState state) {
        if (tool.isCorrectToolForDrops(state)) return true;
        return state.is(ModTags.Blocks.SWORD_HARVESTABLE) && tool.canPerformAction(ItemAbilities.SWORD_DIG);
    }
}
