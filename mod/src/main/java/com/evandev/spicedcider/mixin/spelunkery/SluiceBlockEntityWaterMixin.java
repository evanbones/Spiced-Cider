package com.evandev.spicedcider.mixin.spelunkery;

import com.evandev.spicedcider.compat.spelunkery.ChannelWater;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.ordana.spelunkery.blocks.entity.SluiceBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("spelunkery")
@Mixin(SluiceBlockEntity.class)
public abstract class SluiceBlockEntityWaterMixin {
    @WrapOperation(method = "createFilteredItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getFluidState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/FluidState;"))
    private static FluidState spicedcider$channelFluid(Level level, BlockPos pos, Operation<FluidState> original) {
        return ChannelWater.fluidAbove(level, pos, original.call(level, pos));
    }
}
