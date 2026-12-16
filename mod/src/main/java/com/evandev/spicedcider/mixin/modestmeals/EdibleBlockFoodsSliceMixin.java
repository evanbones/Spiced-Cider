package com.evandev.spicedcider.mixin.modestmeals;

import com.evandev.modest_meals.food.EdibleBlockFoods;
import com.evandev.modest_meals.food.FoodPropertiesAdder;
import com.evandev.spicedcider.content.block.food.PizzaBlock;
import com.evandev.spicedcider.content.food.SlicedFoods;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@IfModLoaded("modest_meals")
@Mixin(value = EdibleBlockFoods.class, remap = false)
public class EdibleBlockFoodsSliceMixin {
    @Inject(method = "getFoodProperties", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$slicedFood(Item item, CallbackInfoReturnable<Optional<FoodProperties>> cir) {
        spicedcider$slicesOf(item).ifPresent(slices -> {
            FoodPropertiesAdder total = new FoodPropertiesAdder();
            total.addFromItem(slices.slice(), slices.count());
            cir.setReturnValue(Optional.of(total.getResult()));
        });
    }

    @Inject(method = "servingsOf", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$sliceServings(ItemStack stack, CallbackInfoReturnable<Optional<EdibleBlockFoods.Servings>> cir) {
        spicedcider$slicesOf(stack.getItem()).ifPresent(slices ->
                cir.setReturnValue(Optional.of(slices.sliced()
                        ? EdibleBlockFoods.Servings.slices(slices.slice(), 1.0F, slices.count())
                        : EdibleBlockFoods.Servings.portions(slices.slice(), slices.count()))));
    }

    @Inject(method = "resolve", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$sliceBite(BlockState state, CallbackInfoReturnable<Optional<EdibleBlockFoods.EdibleBlock>> cir) {
        if (state.getBlock() instanceof PizzaBlock) return;
        SlicedFoods.of(state.getBlock()).ifPresent(slices ->
                cir.setReturnValue(Optional.of(new EdibleBlockFoods.EdibleBlock(slices.slice(), 1.0F))));
    }

    @Unique
    private static Optional<SlicedFoods.Slices> spicedcider$slicesOf(Item item) {
        if (item instanceof BlockItem blockItem && blockItem.getBlock() instanceof PizzaBlock pizza) {
            return Optional.of(new SlicedFoods.Slices(pizza.sliceStack(), PizzaBlock.SLICES, true));
        }
        return SlicedFoods.of(item);
    }
}
