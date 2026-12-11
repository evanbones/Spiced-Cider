package com.evandev.spicedcider.mixin.tide;

import com.evandev.spicedcider.content.roe.RoeMedium;
import com.li64.tide.registries.entities.fish.special.VoidSwimNodeEvaluator;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("tide")
@Mixin(value = VoidSwimNodeEvaluator.class, remap = false)
public class VoidSwimNodeEvaluatorMixin {

    @ModifyReturnValue(method = "getPathTypeOfMob", at = @At("RETURN"))
    private PathType spicedcider$swimThroughTears(PathType original, PathfindingContext context, int x, int y, int z, Mob mob) {
        if (original == PathType.WATER) return original;
        if (mob.level().getFluidState(new BlockPos(x, y, z)).is(RoeMedium.DIMENSIONAL_TEARS)) return PathType.WATER;
        if (original == PathType.BREACH && mob.level().getFluidState(mob.blockPosition()).is(RoeMedium.DIMENSIONAL_TEARS)) return PathType.BLOCKED;
        return original;
    }
}
