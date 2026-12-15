package com.evandev.spicedcider.mixin.asyncparticles;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import neoforge.fun.qu_an.minecraft.asyncparticles.client.compat.create.CreateCompat;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Group;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pigcart.particlerain.config.ParticleData;

@IfModLoaded("create")
@IfModLoaded(value = "asyncparticles", maxVersion = "21.1.5.1-alpha.1")
@IfModLoaded(value = "particlerain", minVersion = "4.0.5")
@Mixin(targets = "pigcart.particlerain.ParticleSpawner", remap = false)
public class CreateRainSpawnerMixin {

    @Group(name = "spicedcider$createTickSkyFX", min = 1, max = 1)
    @Inject(method = "tickSkyFX", at = @At(value = "FIELD", target = "Lpigcart/particlerain/config/ConfigData$CompatibilityOptions;doSpawnHeightLimit:Z"))
    private static void spicedcider$skyFloats(ClientLevel level, Vec3 cameraPos, CallbackInfo ci, @Local(name = "x") float x, @Local(name = "y") float y, @Local(name = "z") float z, @Share("canSpawn") LocalBooleanRef canSpawn) {
        canSpawn.set(CreateCompat.canSpawnWeatherParticleFloorToInt(level, x, y, z));
    }

    @Dynamic
    @Group(name = "spicedcider$createTickSkyFX", min = 1, max = 1)
    @Inject(method = "tickSkyFX", at = @At(value = "FIELD", target = "Lpigcart/particlerain/config/ConfigData$CompatibilityOptions;doSpawnHeightLimit:Z"))
    private static void spicedcider$skyDoubles(ClientLevel level, Vec3 cameraPos, CallbackInfo ci, @Local(name = "x") double x, @Local(name = "y") double y, @Local(name = "z") double z, @Share("canSpawn") LocalBooleanRef canSpawn) {
        canSpawn.set(CreateCompat.canSpawnWeatherParticleFloorToInt(level, x, y, z));
    }

    @Dynamic
    @Group(name = "spicedcider$createTickSkyFX", min = 1, max = 1)
    @Inject(method = "tickSkyFX", at = @At(value = "FIELD", target = "Lpigcart/particlerain/config/ConfigData$CompatibilityOptions;doSpawnHeightLimit:Z"))
    private static void spicedcider$skyMixed(ClientLevel level, Vec3 cameraPos, CallbackInfo ci, @Local(name = "x") double x, @Local(name = "y") float y, @Local(name = "z") double z, @Share("canSpawn") LocalBooleanRef canSpawn) {
        canSpawn.set(CreateCompat.canSpawnWeatherParticleFloorToInt(level, x, y, z));
    }

    @Inject(method = "tickSurfaceFX",
            slice = @Slice(from = @At(value = "INVOKE", target = "Lpigcart/particlerain/ParticleSpawner;getHeight(Lnet/minecraft/client/multiplayer/ClientLevel;DD)I")),
            at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/core/BlockPos$MutableBlockPos;set(DDD)Lnet/minecraft/core/BlockPos$MutableBlockPos;"))
    private static void spicedcider$surface(ClientLevel level, Vec3 cameraPos, CallbackInfo ci, @Local(name = "x") double x, @Local(name = "y") double y, @Local(name = "z") double z, @Share("canSpawn") LocalBooleanRef canSpawn) {
        canSpawn.set(CreateCompat.canSpawnWeatherParticleFloorToInt(level, x, y, z));
    }

    @ModifyExpressionValue(method = {"tickSurfaceFX", "tickSkyFX"}, at = @At(value = "FIELD", target = "Lpigcart/particlerain/config/ParticleData;enabled:Ljava/lang/Boolean;"))
    private static Boolean spicedcider$enabledUnderContraption(Boolean original, @Local ParticleData data, @Share("canSpawn") LocalBooleanRef canSpawn) {
        return original && (!data.needsSkyAccess || canSpawn.get());
    }

    @WrapWithCondition(method = "tickBlockFX", at = @At(value = "INVOKE", target = "Lpigcart/particlerain/config/ParticleData$ParticleStyle;spawn(Lnet/minecraft/client/multiplayer/ClientLevel;DDDLpigcart/particlerain/config/ParticleData;)V"))
    private static boolean spicedcider$blockFX(ParticleData.ParticleStyle instance, ClientLevel level, double x, double y, double z, ParticleData data) {
        return !data.needsSkyAccess || CreateCompat.canSpawnWeatherParticleFloorToInt(level, x, y, z);
    }
}
