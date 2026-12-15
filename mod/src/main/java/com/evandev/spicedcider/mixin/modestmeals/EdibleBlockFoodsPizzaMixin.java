package com.evandev.spicedcider.mixin.modestmeals;

import com.evandev.modest_meals.food.EdibleBlockFoods;
import com.evandev.modest_meals.food.FoodPropertiesAdder;
import com.evandev.spicedcider.content.block.food.PizzaBlock;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@IfModLoaded("modest_meals")
@Mixin(value = EdibleBlockFoods.class, remap = false)
public class EdibleBlockFoodsPizzaMixin {
    @Inject(method = "getFoodProperties", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$pizzaFood(Item item, CallbackInfoReturnable<Optional<FoodProperties>> cir) {
        if (item instanceof BlockItem blockItem && blockItem.getBlock() instanceof PizzaBlock pizza) {
            FoodPropertiesAdder total = new FoodPropertiesAdder();
            total.addFromItem(pizza.sliceStack(), PizzaBlock.SLICES);
            cir.setReturnValue(Optional.of(total.getResult()));
        }
    }

    @Inject(method = "servingsOf", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$pizzaServings(ItemStack stack, CallbackInfoReturnable<Optional<EdibleBlockFoods.Servings>> cir) {
        if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof PizzaBlock pizza) {
            cir.setReturnValue(Optional.of(EdibleBlockFoods.Servings.slices(pizza.sliceStack(), 1.0F, PizzaBlock.SLICES)));
        }
    }
}
