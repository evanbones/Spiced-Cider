package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class BookshelfDropEvents {

    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
        BlockState state = event.getState();
        if (!isBookshelf(state) || !SpicedCiderConfig.feature("bookshelvesDropThemselves")) return;
        Item item = state.getBlock().asItem();
        if (item == Items.AIR) return;
        if (event.getDrops().stream().anyMatch(drop -> drop.getItem().is(item))) return;
        event.getDrops().removeIf(drop -> drop.getItem().is(Items.BOOK));
        event.getDrops().add(new ItemEntity(event.getLevel(), event.getPos().getX() + 0.5, event.getPos().getY() + 0.5, event.getPos().getZ() + 0.5, new ItemStack(item)));
    }

    private static boolean isBookshelf(BlockState state) {
        return state.is(Tags.Blocks.BOOKSHELVES) || state.getBlock() instanceof ChiseledBookShelfBlock;
    }
}
