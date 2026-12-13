package com.evandev.spicedcider.compat.modestmeals;

import com.evandev.modest_meals.trait.FoodTrait;
import com.evandev.modest_meals.trait.impl.EffectGrantTrait;
import com.evandev.modest_meals.trait.impl.HealthAdditionTrait;
import com.evandev.modest_meals.trait.impl.StaminaAdditionTrait;
import com.evandev.modest_meals.trait.impl.StaminaCapacityTrait;
import com.evandev.modest_meals.trait.impl.TemporaryHealthTrait;
import com.evandev.spicedcider.content.food.FoodTiers;
import com.evandev.spicedcider.content.food.hunger.Hunger;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class FoodTierTraits {

    public static List<FoodTrait> apply(ItemStack stack, List<FoodTrait> traits) {
        Optional<FoodTiers.Tier> found = FoodTiers.activeTier(stack);
        if (found.isEmpty()) return FoodTiers.enabled() ? untiered(stack, traits) : traits;
        FoodTiers.Tier tier = found.get();
        FoodTiers tiers = FoodTiers.get();

        List<Holder<MobEffect>> candidates = new ArrayList<>();
        List<FoodTrait> result = new ArrayList<>();
        boolean noHunger = tier.hungerCap() < 0 && Hunger.enabled();
        for (FoodTrait trait : traits) {
            if (trait instanceof HealthAdditionTrait && noHunger) continue;
            if (trait instanceof HealthAdditionTrait && tier.keepHealth()) {
                result.add(trait);
                continue;
            }
            if (trait instanceof HealthAdditionTrait || trait instanceof StaminaAdditionTrait
                    || trait instanceof StaminaCapacityTrait || trait instanceof TemporaryHealthTrait) continue;
            if (trait instanceof EffectGrantTrait grant && beneficial(grant.effect()) && tiers.classified(grant.effect())) {
                candidates.add(grant.effect());
                continue;
            }
            result.add(trait);
        }
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food != null) {
            for (FoodProperties.PossibleEffect possible : food.effects()) {
                Holder<MobEffect> effect = possible.effect().getEffect();
                if (beneficial(effect) && tiers.classified(effect)) candidates.add(effect);
            }
        }

        if (!tier.keepHealth() && !noHunger) {
            float health = tiers.healthOverride(stack).orElseGet(() -> tier.health(stack));
            result.add(0, new HealthAdditionTrait(health, tier.digestTicks(health)));
        }
        if (tier.nourishmentTicks() > 0) {
            tiers.nourishmentEffect().ifPresent(effect -> result.add(grant(effect, tier.nourishmentTicks())));
        }
        tiers.bonus(stack, tier, candidates).ifPresent(bonus -> result.add(grant(bonus.effect(), bonus.ticks())));
        return result;
    }

    private static List<FoodTrait> untiered(ItemStack stack, List<FoodTrait> traits) {
        Optional<Float> override = FoodTiers.get().healthOverride(stack);
        if (override.isEmpty()) return traits;
        List<FoodTrait> result = new ArrayList<>();
        boolean replaced = false;
        for (FoodTrait trait : traits) {
            if (trait instanceof HealthAdditionTrait health) {
                if (!replaced) result.add(new HealthAdditionTrait(override.get(), health.duration()));
                replaced = true;
            } else {
                result.add(trait);
            }
        }
        if (!replaced) result.add(0, new HealthAdditionTrait(override.get(), 0));
        return result;
    }

    private static boolean beneficial(Holder<MobEffect> effect) {
        return effect.value().getCategory() == MobEffectCategory.BENEFICIAL;
    }

    private static EffectGrantTrait grant(Holder<MobEffect> effect, int ticks) {
        return new EffectGrantTrait(effect, ticks, 0, true, false, 0, 1.0F);
    }
}
