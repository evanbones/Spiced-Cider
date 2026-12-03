package com.evandev.spicedcider.content.food;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

import java.util.Map;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class FoodEatSpeedEvents {

    @SubscribeEvent
    public static void setEatSeconds(ModifyDefaultComponentsEvent event) {
        for (Map.Entry<ResourceLocation, Float> entry : FoodTiers.get().eatSeconds().entrySet()) {
            Item item = BuiltInRegistries.ITEM.getOptional(entry.getKey()).orElse(null);
            if (item == null) continue;
            FoodProperties food = item.components().get(DataComponents.FOOD);
            if (food == null) continue;
            FoodProperties faster = new FoodProperties(food.nutrition(), food.saturation(), food.canAlwaysEat(),
                    entry.getValue(), food.usingConvertsTo(), food.effects());
            event.modify(item, builder -> builder.set(DataComponents.FOOD, faster));
        }
    }
}
