package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModTags;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class SeatCarpetEvents {
    private static final boolean OFFGRID = ModList.get().isLoaded("offgrid");

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!OFFGRID || event.getFace() != Direction.UP || event.getEntity().isSecondaryUseActive()) return;
        if (!(event.getItemStack().getItem() instanceof BlockItem item)) return;
        BlockState carpet = item.getBlock().defaultBlockState();
        if (!carpet.is(ModTags.Blocks.OFFGRID_LAYERS) || !carpet.is(ModTags.Blocks.OFFGRID_OVERLAYS)) return;
        if (event.getLevel().getBlockState(event.getPos()).is(ModTags.Blocks.OFFGRID_CARPET_SEATS)) event.setUseBlock(TriState.FALSE);
    }
}
