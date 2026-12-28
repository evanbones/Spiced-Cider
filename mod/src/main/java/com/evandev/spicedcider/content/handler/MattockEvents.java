package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class MattockEvents {

    @SubscribeEvent
    public static void useAsShovel(UseItemOnBlockEvent event) {
        if (event.getUsePhase() != UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK) return;
        if (!event.getItemStack().is(ModTags.Items.MATTOCKS)) return;

        InteractionResult result = Items.IRON_SHOVEL.useOn(event.getUseOnContext());
        if (result.consumesAction()) {
            event.cancelWithResult(ItemInteractionResult.sidedSuccess(event.getLevel().isClientSide()));
        }
    }
}
