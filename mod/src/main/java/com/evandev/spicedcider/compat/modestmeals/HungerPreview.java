package com.evandev.spicedcider.compat.modestmeals;

import com.evandev.modest_meals.client.HoveredEdibleBlock;
import com.evandev.modest_meals.food.EdibleBlockFoods;
import com.evandev.modest_meals.food.FoodValues;
import com.evandev.spicedcider.content.food.FoodTiers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public final class HungerPreview {
    public record Food(float pips, int cap) {
    }

    public static Optional<Food> of(Player player) {
        ItemStack held = FoodValues.resolveHeldFood(player);
        if (!held.isEmpty()) return food(held, 1.0F);
        return HoveredEdibleBlock.get(player).flatMap(bite -> food(bite.stack(), bite.biteScale()));
    }

    private static Optional<Food> food(ItemStack stack, float scale) {
        float pips = FoodValues.healthPoints(stack) * scale;
        if (pips <= 0) return Optional.empty();
        return Optional.of(new Food(pips, FoodTiers.get().hungerCap(stack)));
    }
}
