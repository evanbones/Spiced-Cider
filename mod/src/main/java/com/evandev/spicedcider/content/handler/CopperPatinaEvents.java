package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.registry.ModItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class CopperPatinaEvents {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onScrape(BlockEvent.BlockToolModificationEvent event) {
        if (event.isSimulated() || event.getItemAbility() != ItemAbilities.AXE_SCRAPE) return;
        Level level = event.getContext().getLevel();
        Player player = event.getPlayer();
        if (level.isClientSide() || player != null && player.hasInfiniteMaterials()) return;
        if (!SpicedCiderConfig.feature("copperPatina") || WeatheringCopper.getPrevious(event.getState()).isEmpty()) return;
        Block.popResourceFromFace(level, event.getContext().getClickedPos(), event.getContext().getClickedFace(), new ItemStack(ModItems.COPPER_PATINA.get()));
    }
}
