package com.evandev.spicedcider.content.food;

import com.evandev.spicedcider.content.food.hunger.Hunger;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

public final class QuickFood {
    private static final float DEFAULT_EAT_SECONDS = 1.6F;

    public static int tierEatTicks(ItemStack stack) {
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food == null || food.eatSeconds() != DEFAULT_EAT_SECONDS || !Hunger.enabled()) return 0;
        return FoodTiers.activeTier(stack).map(FoodTiers.Tier::eatTicks).orElse(0);
    }

    public static int eatTicks(ItemStack stack) {
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food == null) return -1;
        int tier = tierEatTicks(stack);
        return tier > 0 ? tier : food.eatDurationTicks();
    }

    public static boolean eatenOnTheMove(ItemStack stack) {
        int limit = FoodTiers.get().moveEatTicks();
        if (limit <= 0) return false;
        int ticks = eatTicks(stack);
        return ticks >= 0 && ticks <= limit;
    }

    public static boolean eatingOnTheMove(LivingEntity entity) {
        return entity.isUsingItem() && eatenOnTheMove(entity.getUseItem());
    }
}
