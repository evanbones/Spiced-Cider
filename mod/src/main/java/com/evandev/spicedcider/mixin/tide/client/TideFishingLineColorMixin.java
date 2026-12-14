package com.evandev.spicedcider.mixin.tide.client;

import com.evandev.spicedcider.compat.tide.FishingLineColors;
import com.li64.tide.registries.entities.misc.fishing.TideFishingHookRenderer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("tide")
@Mixin(value = TideFishingHookRenderer.class, remap = false)
public class TideFishingLineColorMixin {

    @WrapOperation(method = "renderConnectingString", at = @At(value = "INVOKE", target = "Lcom/li64/tide/registries/items/FishingLineItem;getColor(Lnet/minecraft/world/item/ItemStack;)Ljava/lang/String;"))
    private String spicedcider$dyedLine(ItemStack line, Operation<String> original, @Local int segment) {
        return FishingLineColors.color(line, segment, original.call(line));
    }
}
