package com.evandev.spicedcider.mixin.manuallabour;

import com.evandev.manual_labour.content.block.entity.WorkstoneBlockEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("manual_labour")
@Mixin(targets = "com.evandev.manual_labour.content.block.entity.dispenser.WorkstoneDispenseBehavior", remap = false)
public class WorkstoneDispenserNoToolMixin {

    @WrapOperation(
            method = "tryDispenseStackOnWorkstone",
            at = @At(value = "INVOKE", target = "Lcom/evandev/manual_labour/content/block/entity/WorkstoneBlockEntity;canAddItem(Lnet/minecraft/world/item/ItemStack;)Z")
    )
    private boolean spicedcider$onlyPlaceProcessable(WorkstoneBlockEntity workstone, ItemStack stack, Operation<Boolean> original) {
        return workstone.hasAnyRecipeFor(stack) && original.call(workstone, stack);
    }
}
