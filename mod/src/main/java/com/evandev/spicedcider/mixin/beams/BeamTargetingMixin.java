package com.evandev.spicedcider.mixin.beams;

import com.evandev.spicedcider.compat.beams.BeamTargets;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.syl.beams.blockentities.BeamBlockEntity;
import com.syl.beams.targeting.BeamTargeting;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@IfModLoaded("beams")
@Mixin(value = BeamTargeting.class, remap = false)
public class BeamTargetingMixin {

    @WrapOperation(method = "find", at = @At(value = "INVOKE", target = "Lcom/syl/beams/targeting/BeamTargeting;isOccluded(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Z"))
    private static boolean spicedcider$occludedAtBeamSurface(Level level, Vec3 from, Vec3 to, Operation<Boolean> original, @Local BeamBlockEntity.BeamLink link) {
        return BeamTargets.occluded(level, from, to, link);
    }

    @ModifyReturnValue(method = "find", at = @At("RETURN"))
    private static Optional<BeamTargeting.Result> spicedcider$anchorHitBoxes(Optional<BeamTargeting.Result> original, Level level, Vec3 rayOrigin, Vec3 rayEnd, Iterable<BeamBlockEntity> candidates) {
        if (original.isPresent()) return original;
        return BeamTargets.findByHitBox(rayOrigin, rayEnd, candidates);
    }
}
