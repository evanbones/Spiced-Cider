package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.item.HandLanternItem;
import com.evandev.spicedcider.content.item.MiningHelmetItem;
import com.evandev.spicedcider.registry.ModDataComponents;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class HandLanternEvents {
    @SubscribeEvent
    public static void onItemJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof ItemEntity item)) return;
        ItemStack stack = item.getItem();
        if (HandLanternItem.isLit(stack) || MiningHelmetItem.isLit(stack)) {
            ItemStack unlit = stack.copy();
            unlit.set(ModDataComponents.LIT.get(), false);
            item.setItem(unlit);
        }
    }
}
