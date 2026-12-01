package com.evandev.spicedcider.mixin.amendments;

import com.evandev.spicedcider.mixin.minecraft.LivingEntityJumpingAccessor;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.amendments.common.SurfaceSwimming;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("amendments")
@Mixin(SurfaceSwimming.class)
public abstract class SurfaceSwimmingShallowMixin {
    @ModifyExpressionValue(method = "getWaterSurfaceY", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;blockPosition()Lnet/minecraft/core/BlockPos;"))
    private static BlockPos spicedcider$scanFromWater(BlockPos pos, Entity entity) {
        Level level = entity.level();
        if (!level.getFluidState(pos).is(FluidTags.WATER) && level.getFluidState(pos.above()).is(FluidTags.WATER)) {
            return pos.above();
        }
        return pos;
    }

    @ModifyReturnValue(method = "canWallKick", at = @At("RETURN"))
    private static boolean spicedcider$jumpOutOfShallowWater(boolean original, LivingEntity entity) {
        return original || entity instanceof LivingEntityJumpingAccessor jumper && jumper.spicedcider$isJumping();
    }
}
