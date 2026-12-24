package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.entities.horse.HorseMotion;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityRiderViewMixin {

    @Inject(method = "onPassengerTurned", at = @At("HEAD"))
    private void spicedcider$limitRiderView(Entity rider, CallbackInfo ci) {
        if ((Object) this instanceof AbstractHorse horse && HorseMotion.isRealistic(horse)) HorseMotion.limitView(rider, horse.yBodyRot);
    }
}
