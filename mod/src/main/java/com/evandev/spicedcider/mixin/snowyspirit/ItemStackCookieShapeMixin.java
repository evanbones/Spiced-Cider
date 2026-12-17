package com.evandev.spicedcider.mixin.snowyspirit;

import com.evandev.spicedcider.util.CookieShapes;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("snowyspirit")
@Mixin(ItemStack.class)
public class ItemStackCookieShapeMixin {

    @WrapMethod(method = "isSameItemSameComponents")
    private static boolean spicedcider$stackAcrossShapes(ItemStack a, ItemStack b, Operation<Boolean> original) {
        return original.call(a, b) || CookieShapes.differOnlyInShape(a, b);
    }

    @WrapMethod(method = "matches")
    private static boolean spicedcider$exactMatchKeepsShape(ItemStack a, ItemStack b, Operation<Boolean> original) {
        return CookieShapes.strictly(() -> original.call(a, b));
    }

    @Inject(method = "grow", at = @At("HEAD"))
    private void spicedcider$majorityShape(int amount, CallbackInfo ci) {
        CookieShapes.beforeGrow((ItemStack) (Object) this, amount);
    }

    @Inject(method = "inventoryTick", at = @At("HEAD"))
    private void spicedcider$assignShape(Level level, Entity entity, int slot, boolean selected, CallbackInfo ci) {
        if (!level.isClientSide()) CookieShapes.assign((ItemStack) (Object) this, level.random);
    }
}
