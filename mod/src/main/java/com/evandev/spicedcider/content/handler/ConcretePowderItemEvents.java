package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ConcretePowderBlock;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class ConcretePowderItemEvents {

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof ItemEntity item) || item.level().isClientSide() || !item.isInWater()) return;
        ItemStack stack = item.getItem();
        if (!(stack.getItem() instanceof BlockItem blockItem) || !(blockItem.getBlock() instanceof ConcretePowderBlock powder)) return;
        if (!SpicedCiderConfig.feature("concretePowderItemsHarden")) return;
        ItemStack concrete = stack.transmuteCopy(powder.concrete, stack.getCount());
        if (concrete.isEmpty()) return;
        item.setItem(concrete);
    }
}
