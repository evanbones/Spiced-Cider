package com.evandev.spicedcider.mixin.offgrid;

import com.evandev.spicedcider.content.entity.PaintingClearance;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.tazer.offgrid.world.SurfaceMounts;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("offgrid")
@Mixin(value = SurfaceMounts.class, remap = false)
public abstract class SurfaceMountsFloorCoveringMixin {
    @WrapOperation(method = "survives(Lnet/minecraft/world/entity/decoration/HangingEntity;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;noCollision(Lnet/minecraft/world/entity/Entity;)Z"))
    private static boolean spicedcider$ignoreFloorCovering(Level level, Entity entity, Operation<Boolean> original) {
        return PaintingClearance.noCollision(level, entity);
    }
}
