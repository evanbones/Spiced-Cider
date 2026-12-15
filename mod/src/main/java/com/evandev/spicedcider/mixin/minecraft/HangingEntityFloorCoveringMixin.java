package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.content.entity.PaintingClearance;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(HangingEntity.class)
public abstract class HangingEntityFloorCoveringMixin {
    @WrapOperation(method = "survives", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;noCollision(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean spicedcider$ignoreFloorCovering(Level level, Entity entity, Operation<Boolean> original) {
        return PaintingClearance.noCollision(level, entity);
    }
}
