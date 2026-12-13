package com.evandev.spicedcider.mixin.spelunkery;

import com.evandev.spicedcider.compat.spelunkery.ChannelWater;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.ordana.spelunkery.blocks.ChannelSluiceBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("spelunkery")
@Mixin(ChannelSluiceBlock.class)
public abstract class ChannelSluiceWaterMixin {
    @Inject(method = "getFlow", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$channelFlow(Level level, BlockState state, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (!ChannelWater.enabled() || ChannelWater.level(state) == 0) return;
        if (!ChannelWater.flowing(level, pos, state)) {
            cir.setReturnValue(0);
            return;
        }
        int grates = 0;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (ChannelWater.grated(state, direction)) grates++;
        }
        cir.setReturnValue(Math.max(1, grates));
    }

    @Inject(method = "randomTick", at = @At("HEAD"))
    private void spicedcider$updateWater(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        ChannelWater.update(level, pos);
    }

    @WrapOperation(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getFluidState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/FluidState;"))
    private FluidState spicedcider$channelFluid(ServerLevel level, BlockPos pos, Operation<FluidState> original) {
        return ChannelWater.fluidAbove(level, pos, original.call(level, pos));
    }
}
