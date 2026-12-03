package com.evandev.spicedcider.content.food;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class FoodTierEvents {

    @SubscribeEvent
    public static void onFinishEating(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof Player player) || player.getAbilities().instabuild) return;
        ItemStack stack = event.getItem();
        int ticks = FoodTiers.get().cooldown(stack.getItem());
        if (ticks > 0) player.getCooldowns().addCooldown(stack.getItem(), ticks);
    }
}
