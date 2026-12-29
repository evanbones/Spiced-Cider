package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.util.StormlessSky;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Monster.class)
public abstract class MonsterThunderstormSpawnMixin {

    @ModifyExpressionValue(method = "isDarkEnoughToSpawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;isThundering()Z"))
    private static boolean spicedcider$ignoreThunder(boolean original) {
        return original && !SpicedCiderConfig.COMMON.noThunderstormSpawning.get();
    }

    @WrapOperation(method = "isDarkEnoughToSpawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/ServerLevelAccessor;getMaxLocalRawBrightness(Lnet/minecraft/core/BlockPos;)I"))
    private static int spicedcider$brightnessWithoutThunder(ServerLevelAccessor level, BlockPos pos, Operation<Integer> original) {
        if (level.getLevel().getThunderLevel(1.0F) <= 0.0F || !SpicedCiderConfig.COMMON.noThunderstormSpawning.get()) return original.call(level, pos);
        return level.getMaxLocalRawBrightness(pos, StormlessSky.darken(level.getLevel()));
    }
}
