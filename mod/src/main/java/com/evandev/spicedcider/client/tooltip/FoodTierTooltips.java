package com.evandev.spicedcider.client.tooltip;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.food.FoodTiers;
import com.evandev.spicedcider.content.food.QuickFood;
import com.evandev.spicedcider.content.food.hunger.Hunger;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class FoodTierTooltips {
    private static final String PREFIX = "spicedcider.tooltip.food_tier.";
    private static final int DEFAULT_EAT_TICKS = 32;

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        FoodTiers.Tier tier = FoodTiers.activeTier(stack).orElse(null);
        if (tier == null || tier.hungerCap() <= 0) return;
        String key = PREFIX + tier.name();
        if (!I18n.exists(key)) return;

        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
        if (Screen.hasShiftDown() && Hunger.enabled()) {
            int cap = FoodTiers.get().hungerCap(stack);
            String apples = cap % 2 == 0 ? String.valueOf(cap / 2) : String.valueOf(cap / 2.0F);
            lines.add(detail(Component.translatable(PREFIX + "cap", apples)));
            int ticks = QuickFood.eatTicks(stack);
            if (ticks >= 0 && ticks < DEFAULT_EAT_TICKS) lines.add(detail(Component.translatable(PREFIX + "quick")));
            if (ticks > DEFAULT_EAT_TICKS) lines.add(detail(Component.translatable(PREFIX + "slow")));
        }
        List<Component> tooltip = event.getToolTip();
        tooltip.addAll(Math.min(1, tooltip.size()), lines);
    }

    private static Component detail(Component line) {
        return Component.literal(" ").append(line.copy().withStyle(ChatFormatting.DARK_GRAY));
    }
}
