package com.evandev.spicedcider.mixin.getoverit;

import com.bawnorton.mixinsquared.TargetHandler;
import com.evandev.spicedcider.compat.getoverit.LedgeClimb;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("getoverit")
@Mixin(value = Player.class, priority = 1500)
public abstract class LedgeProbeMixin {

    @TargetHandler(mixin = "kobber.getoverit.mixin.minecraft.PlayerMixin", name = "onTravel")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;noCollision(Lnet/minecraft/world/phys/AABB;)Z"))
    private boolean spicedcider$probeRealLedge(Level level, AABB box, Operation<Boolean> original) {
        Player player = (Player) (Object) this;
        if (player.isLocalPlayer() && LedgeClimb.reworked()) return LedgeClimb.ledgeReachable(player);
        return original.call(level, box);
    }
}
