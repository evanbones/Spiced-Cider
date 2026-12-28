package com.evandev.spicedcider.mixin.nomansland;

import com.evandev.spicedcider.content.dripping.DryMortars;
import com.farcr.nomansland.common.blockentity.TapBlockEntity;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("nomansland")
@IfModLoaded("manual_labour")
@Mixin(value = TapBlockEntity.class, remap = false)
public class TapBlockEntityDryMortarMixin {
    @WrapMethod(method = "findTarget")
    private static BlockPos spicedcider$skipMortars(Level level, BlockPos tap, Operation<BlockPos> original) {
        BlockPos target = original.call(level, tap);
        return target != null && DryMortars.rejectsDrips(level.getBlockState(target)) ? null : target;
    }
}
