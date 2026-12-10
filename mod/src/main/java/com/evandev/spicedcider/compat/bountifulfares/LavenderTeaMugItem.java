package com.evandev.spicedcider.compat.bountifulfares;

import com.evandev.spicedcider.registry.ModDrinkware;
import net.hecco.bountifulfares.definition.item.custom.TeaCupItem;
import net.hecco.bountifulfares.registry.content.BFItems;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class LavenderTeaMugItem extends TeaCupItem {

    public LavenderTeaMugItem() {
        super(List.of(MobEffects.BLINDNESS, MobEffects.DARKNESS),
                new Item.Properties()
                        .stacksTo(16)
                        .food(new FoodProperties.Builder()
                                .nutrition(4)
                                .saturationModifier(1.0F)
                                .alwaysEdible()
                                .build()));
    }

    @Override
    public @NotNull ItemStack finishUsingItem(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (result.is(BFItems.CUP.get())) {
            return new ItemStack(ModDrinkware.CERAMIC_MUG.get(), result.getCount());
        }
        return result;
    }
}
