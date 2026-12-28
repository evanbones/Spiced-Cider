package com.evandev.spicedcider.mixin.shieldexp;

import com.evandev.spicedcider.content.handler.ParryEffects;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("shieldexp")
@Mixin(targets = "org.infernalstudios.shieldexp.events.ShieldEvents", remap = false)
public class ShieldParryEffectsMixin {

    @WrapOperation(method = "onLivingHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"))
    private static void spicedcider$meleeParry(Level level, Player listener, BlockPos pos, SoundEvent sound, SoundSource source, float volume, float pitch, Operation<Void> original, @Local(argsOnly = true) LivingEntity defender) {
        if (!ParryEffects.play(defender, sound)) original.call(level, listener, pos, sound, source, volume, pitch);
    }

    @WrapOperation(method = "handleExplosion", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"))
    private static void spicedcider$explosionParry(Level level, Player listener, BlockPos pos, SoundEvent sound, SoundSource source, float volume, float pitch, Operation<Void> original, @Local(argsOnly = true) Player defender) {
        if (!ParryEffects.play(defender, sound)) original.call(level, listener, pos, sound, source, volume, pitch);
    }

    @WrapOperation(method = "onProjectileImpact", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"))
    private static void spicedcider$projectileParry(Level level, Player listener, BlockPos pos, SoundEvent sound, SoundSource source, float volume, float pitch, Operation<Void> original, @Local(argsOnly = true, ordinal = 0) Entity defender) {
        if (!ParryEffects.play(defender, sound)) original.call(level, listener, pos, sound, source, volume, pitch);
    }
}
