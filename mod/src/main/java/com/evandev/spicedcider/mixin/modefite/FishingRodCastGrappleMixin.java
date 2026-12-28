package com.evandev.spicedcider.mixin.modefite;

import com.evandev.spicedcider.client.fishing.GrapplingHookCast;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("modefite")
@Mixin(targets = "timmychips.modefiteitemdefinitions.property.resolver.condition.FishingRodCastBool", remap = false)
public class FishingRodCastGrappleMixin {

    @ModifyReturnValue(method = "getValue", at = @At("RETURN"))
    private boolean spicedcider$grappleCast(boolean cast, @Local(argsOnly = true) ItemStack stack, @Local(argsOnly = true) LivingEntity entity) {
        return cast && GrapplingHookCast.isHeldRod(stack, entity) || GrapplingHookCast.isCast(stack, entity);
    }
}
