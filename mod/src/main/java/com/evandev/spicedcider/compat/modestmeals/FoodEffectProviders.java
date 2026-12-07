package com.evandev.spicedcider.compat.modestmeals;

import com.evandev.modest_meals.food.FoodValues;
import com.evandev.modest_meals.trait.FoodTrait;
import com.evandev.modest_meals.trait.impl.EffectGrantTrait;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class FoodEffectProviders {
    public static List<FoodProperties.PossibleEffect> effects(ItemStack stack) {
        List<FoodProperties.PossibleEffect> effects = new ArrayList<>();
        for (FoodTrait trait : FoodValues.displayTraits(stack)) {
            if (trait instanceof EffectGrantTrait grant) {
                effects.add(new FoodProperties.PossibleEffect(() -> new MobEffectInstance(grant.effect(), grant.duration(), grant.amplifier()), grant.probability()));
            }
        }
        return effects;
    }
}
