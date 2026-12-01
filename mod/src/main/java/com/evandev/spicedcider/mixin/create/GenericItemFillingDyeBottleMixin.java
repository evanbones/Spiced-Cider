package com.evandev.spicedcider.mixin.create;

import com.evandev.spicedcider.compat.create.BasinDyeing;
import com.evandev.spicedcider.content.dyeing.DyedWater;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.content.fluids.transfer.GenericItemFilling;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("create")
@Mixin(value = GenericItemFilling.class, remap = false)
public class GenericItemFillingDyeBottleMixin {
    @Inject(method = "fillItem", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$fillDyeBottle(Level world, int requiredAmount, ItemStack stack, FluidStack availableFluid, CallbackInfoReturnable<ItemStack> cir) {
        if (!stack.is(Items.GLASS_BOTTLE) || !DyedWater.isDyed(availableFluid) || !BasinDyeing.enabled()) return;
        Item bottle = BasinDyeing.dyeBottle();
        if (bottle == null) return;
        int color = DyedWater.color(availableFluid);
        availableFluid.shrink(requiredAmount);
        stack.shrink(1);
        cir.setReturnValue(BasinDyeing.fillBottle(bottle, color));
    }
}
