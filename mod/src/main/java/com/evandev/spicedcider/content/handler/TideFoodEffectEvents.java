package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class TideFoodEffectEvents {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void removeDuplicateTideFoodEffects(ModifyDefaultComponentsEvent event) {
        for (Item item : BuiltInRegistries.ITEM) {
            if (!BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("tide")) continue;
            FoodProperties food = item.components().get(DataComponents.FOOD);
            if (food == null || food.effects().size() < 2) continue;
            Set<List<Object>> seen = new HashSet<>();
            List<FoodProperties.PossibleEffect> effects = new ArrayList<>();
            for (FoodProperties.PossibleEffect possible : food.effects()) {
                MobEffectInstance effect = possible.effect();
                if (seen.add(List.of(effect.getEffect(), effect.getDuration(), effect.getAmplifier(), possible.probability()))) effects.add(possible);
            }
            if (effects.size() == food.effects().size()) continue;
            FoodProperties replaced = new FoodProperties(food.nutrition(), food.saturation(), food.canAlwaysEat(), food.eatSeconds(), food.usingConvertsTo(), effects);
            event.modify(item, builder -> builder.set(DataComponents.FOOD, replaced));
        }
    }
}
