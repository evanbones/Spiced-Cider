package com.evandev.spicedcider.mixin.create;

import com.evandev.spicedcider.compat.create.BasinDyeing;
import com.evandev.spicedcider.content.dyeing.DyedWater;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.content.fluids.transfer.GenericItemEmptying;
import net.createmod.catnip.data.Pair;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("create")
@Mixin(value = GenericItemEmptying.class, remap = false)
public class GenericItemEmptyingDyeBottleMixin {
    @Inject(method = "canItemBeEmptied", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$dyeBottleEmpties(Level world, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (BasinDyeing.isDyeBottle(stack) && BasinDyeing.enabled()) cir.setReturnValue(true);
    }

    @Inject(method = "emptyItem", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$emptyDyeBottle(Level level, ItemStack stack, boolean simulate, CallbackInfoReturnable<Pair<FluidStack, ItemStack>> cir) {
        if (!BasinDyeing.isDyeBottle(stack) || !BasinDyeing.enabled()) return;
        FluidStack fluid = DyedWater.of(BasinDyeing.bottleColor(stack), BasinDyeing.BOTTLE);
        if (!simulate) stack.shrink(1);
        cir.setReturnValue(Pair.of(fluid, new ItemStack(Items.GLASS_BOTTLE)));
    }
}
