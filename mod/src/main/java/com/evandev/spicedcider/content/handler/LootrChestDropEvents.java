package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.lootr.LootrOriginalChest;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class LootrChestDropEvents {
    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
        if (event.getBlockEntity() == null) return;
        Block original = LootrOriginalChest.of(event.getBlockEntity());
        if (original == null || original.asItem() == Items.AIR) return;
        for (ItemEntity drop : event.getDrops()) {
            ItemStack stack = drop.getItem();
            if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof ChestBlock) {
                if (item.getBlock() != original) drop.setItem(new ItemStack(original.asItem(), stack.getCount()));
                return;
            }
        }
        BlockPos pos = event.getPos();
        event.getDrops().add(new ItemEntity(event.getLevel(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, new ItemStack(original.asItem())));
    }
}
