package com.evandev.spicedcider.compat.nirvana;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.content.food.FoodTiers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

import java.util.List;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class LongBrownieHigh {
    private static final ResourceLocation BROWNIE = ResourceLocation.fromNamespaceAndPath("nirvana", "weed_brownie");
    private static final ResourceLocation PEACE = ResourceLocation.fromNamespaceAndPath("nirvana", "peace");
    private static final int DURATION = 8 * 60 * 20;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void lengthenHigh(ModifyDefaultComponentsEvent event) {
        if (!SpicedCiderConfig.startupOr(SpicedCiderConfig.STARTUP.nirvanaLongBrownieHigh, false)) return;
        Item item = BuiltInRegistries.ITEM.getOptional(BROWNIE).orElse(null);
        if (item == null) return;
        FoodProperties food = item.components().get(DataComponents.FOOD);
        if (food == null) return;
        List<FoodProperties.PossibleEffect> effects = food.effects().stream().map(LongBrownieHigh::lengthen).toList();
        Float seconds = FoodTiers.get().eatSeconds().get(BROWNIE);
        FoodProperties longer = new FoodProperties(food.nutrition(), food.saturation(), food.canAlwaysEat(),
                seconds != null ? seconds : food.eatSeconds(), food.usingConvertsTo(), effects);
        event.modify(item, builder -> builder.set(DataComponents.FOOD, longer));
    }

    private static FoodProperties.PossibleEffect lengthen(FoodProperties.PossibleEffect effect) {
        MobEffectInstance instance = effect.effect();
        if (!instance.getEffect().is(PEACE)) return effect;
        MobEffectInstance longer = new MobEffectInstance(instance.getEffect(), DURATION, instance.getAmplifier(),
                instance.isAmbient(), instance.isVisible(), instance.showIcon());
        return new FoodProperties.PossibleEffect(() -> longer, effect.probability());
    }
}
