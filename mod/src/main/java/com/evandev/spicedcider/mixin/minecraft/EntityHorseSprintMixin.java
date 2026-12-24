package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.entities.horse.HorseMotion;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public class EntityHorseSprintMixin {

    @ModifyReturnValue(method = "canSprint", at = @At("RETURN"))
    private boolean spicedcider$horsesGallop(boolean original) {
        return original || HorseMotion.isRealistic((Entity) (Object) this);
    }
}
