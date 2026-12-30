package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.compat.spelunkery.SpringWaterAsWater;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.ChangeOverTimeBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChangeOverTimeBlock.class)
public interface SpringWaterOxidationMixin {

    @Inject(method = "changeOverTime", at = @At("HEAD"), cancellable = true)
    private void spicedcider$oxidizeInSpringWater(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (!(this instanceof WeatheringCopper copper) || !SpringWaterAsWater.oxidizesCopper(level, pos)) return;
        if (random.nextFloat() < SpringWaterAsWater.OXIDATION_CHANCE) {
            copper.getNext(state).ifPresent(next -> level.setBlockAndUpdate(pos, next));
        }
        ci.cancel();
    }
}
