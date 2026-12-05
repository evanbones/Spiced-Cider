package com.evandev.spicedcider.mixin.nomansland;

import com.evandev.spicedcider.compat.nomansland.tap.TapSources;
import com.farcr.nomansland.common.blockentity.TapBlockEntity;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@IfModLoaded("nomansland")
@Mixin(value = TapBlockEntity.class, remap = false)
public class TapBlockEntityTankSourceMixin {
    @ModifyVariable(method = "generic", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private static BlockState spicedcider$tanksIgnoreWaterlogging(BlockState source, @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true, ordinal = 0) BlockPos sourcePos) {
        return TapSources.withoutHiddenWater(level, sourcePos, source);
    }
}
