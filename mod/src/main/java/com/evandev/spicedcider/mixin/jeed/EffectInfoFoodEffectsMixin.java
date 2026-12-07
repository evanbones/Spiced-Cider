package com.evandev.spicedcider.mixin.jeed;

import com.evandev.spicedcider.compat.modestmeals.FoodEffectProviders;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@IfModLoaded("jeed")
@IfModLoaded("modest_meals")
@Mixin(targets = "net.mehvahdjukaar.jeed.common.EffectInfo", remap = false)
public class EffectInfoFoodEffectsMixin {
    @WrapOperation(method = "buildStaticCache", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/food/FoodProperties;effects()Ljava/util/List;"))
    private static List<FoodProperties.PossibleEffect> spicedcider$eatenEffects(FoodProperties food, Operation<List<FoodProperties.PossibleEffect>> original, @Local Item item) {
        return FoodEffectProviders.effects(new ItemStack(item));
    }
}
