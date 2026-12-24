package com.evandev.spicedcider.mixin.notenoughanimations;

import com.evandev.spicedcider.entities.horse.HorseGait;
import com.evandev.spicedcider.entities.horse.ReinSway;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("notenoughanimations")
@Mixin(targets = "dev.tr7zw.notenoughanimations.animations.fullbody.HorseAnimation", remap = false)
public class HorseAnimationMixin {

    @WrapOperation(method = "apply", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;cos(F)F"))
    private float spicedcider$followGait(float angle, Operation<Float> original, @Local(argsOnly = true) AbstractClientPlayer rider, @Local HumanoidArm arm) {
        if (!(rider.getVehicle() instanceof AbstractHorse horse) || !HorseGait.isEnabled(horse)) return original.call(angle);
        float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
        ReinSway.hold(arm, HorseGait.of(horse).pose(partialTick).reinSway());
        return 0.0F;
    }
}
