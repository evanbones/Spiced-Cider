package com.evandev.spicedcider.mixin.spelunkery;

import com.evandev.spicedcider.compat.spelunkery.SluiceSift;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.ordana.spelunkery.blocks.entity.SluiceBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("spelunkery")
@Mixin(SluiceBlockEntity.class)
public abstract class SluiceSiftTriggerMixin {
    @WrapOperation(method = "createFilteredItems", at = @At(value = "INVOKE", target = "Lcom/ordana/spelunkery/blocks/entity/SluiceBlockEntity;suckInItems(Lnet/minecraft/world/Container;Lnet/minecraft/world/item/ItemStack;)Z"))
    private static boolean spicedcider$triggerSift(Container container, ItemStack stack, Operation<Boolean> original,
                                                   @Local(argsOnly = true) BlockPos pos, @Local(argsOnly = true) Level level) {
        ItemStack result = stack.copy();
        boolean added = original.call(container, stack);
        if (added && level instanceof ServerLevel serverLevel) SluiceSift.trigger(serverLevel, pos, result);
        return added;
    }
}
