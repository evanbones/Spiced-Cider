package com.evandev.spicedcider.mixin.spelunkery;

import com.evandev.spicedcider.compat.spelunkery.SluiceSift;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.ordana.spelunkery.blocks.ChannelSluiceBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("spelunkery")
@Mixin(ChannelSluiceBlock.class)
public abstract class ChannelSluicePassiveSiftMixin {
    @WrapOperation(method = "randomTick", at = @At(value = "INVOKE", target = "Lcom/ordana/spelunkery/blocks/entity/SluiceBlockEntity;suckInItems(Lnet/minecraft/world/Container;Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean spicedcider$triggerPassiveSift(Container container, ItemStack stack, Operation<Boolean> original,
                                                   @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true) BlockPos pos) {
        ItemStack result = stack.copy();
        boolean added = original.call(container, stack);
        if (added) SluiceSift.trigger(level, pos, result);
        return added;
    }
}
