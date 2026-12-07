package com.evandev.spicedcider.mixin.create;

import com.evandev.spicedcider.compat.create.HoneyGlue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("create")
@Mixin(targets = "com.simibubi.create.content.contraptions.glue.SuperGlueEntity")
public class SuperGlueEntityHoneyParticlesMixin {

    @WrapOperation(method = "spawnParticles", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;sendParticles(Lnet/minecraft/core/particles/ParticleOptions;DDDIDDDD)I"))
    private int spicedcider$honeyParticles(ServerLevel level, ParticleOptions particle, double x, double y, double z, int count, double dx, double dy, double dz, double speed, Operation<Integer> original) {
        if (particle == ParticleTypes.ITEM_SLIME && HoneyGlue.isHoney()) particle = HoneyGlue.particle();
        return original.call(level, particle, x, y, z, count, dx, dy, dz, speed);
    }
}
