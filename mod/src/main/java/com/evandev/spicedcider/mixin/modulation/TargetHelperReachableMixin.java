package com.evandev.spicedcider.mixin.modulation;

import com.evandev.modulation.util.TargetHelper;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Path;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@IfModLoaded("modulation")
@Mixin(value = TargetHelper.class, remap = false)
public class TargetHelperReachableMixin {

    @Unique
    private static final double spicedcider$CLOSE_RANGE_SQR = 3.0 * 3.0;

    @ModifyReturnValue(method = "getTargetingMobs", at = @At("RETURN"))
    private static List<Mob> spicedcider$onlyThreateningMobs(List<Mob> mobs, @Local(argsOnly = true) Player player) {
        if (mobs.isEmpty()) {
            return mobs;
        }
        return mobs.stream().filter(mob -> spicedcider$canThreaten(mob, player)).toList();
    }

    @Unique
    private static boolean spicedcider$canThreaten(Mob mob, Player player) {
        if (!mob.hasLineOfSight(player)) {
            return false;
        }
        if (mob instanceof RangedAttackMob || mob instanceof FlyingMob) {
            return true;
        }
        if (mob.distanceToSqr(player) <= spicedcider$CLOSE_RANGE_SQR) {
            return true;
        }
        Path path = mob.getNavigation().getPath();
        return path != null && path.canReach();
    }
}
