package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.registry.ModParticleTypes;
import com.evandev.spicedcider.registry.ModSounds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class ParryEffects {
    private static final ResourceLocation PARRY_SOUND = ResourceLocation.fromNamespaceAndPath("shieldexp", "parry_sound");
    private static final int SPARKS = 18;
    private static final double SHIELD_DISTANCE = 0.95;

    public static boolean play(Entity defender, SoundEvent sound) {
        if (!SpicedCiderConfig.feature("parryEffects") || !PARRY_SOUND.equals(BuiltInRegistries.SOUND_EVENT.getKey(sound))) return false;
        if (!(defender.level() instanceof ServerLevel level)) return true;
        RandomSource random = level.getRandom();
        Vec3 facing = Vec3.directionFromRotation(0.0F, defender.getYHeadRot());
        Vec3 side = new Vec3(-facing.z, 0.0, facing.x);
        Vec3 shield = defender.position().add(0.0, defender.getBbHeight() * 0.7, 0.0).add(facing.scale(SHIELD_DISTANCE));
        level.sendParticles(ModParticleTypes.PARRY_FLASH.get(), shield.x, shield.y, shield.z, 1, 0.0, 0.0, 0.0, 0.0);
        for (int i = 0; i < SPARKS; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double spread = 0.15 + random.nextDouble() * 0.3;
            Vec3 burst = side.scale(Math.cos(angle) * spread).add(facing.scale(0.05 + random.nextDouble() * 0.2)).add(0.0, Math.sin(angle) * spread + 0.08, 0.0);
            level.sendParticles(ModParticleTypes.PARRY_SPARK.get(), shield.x, shield.y, shield.z, 0, burst.x, burst.y, burst.z, 1.0);
        }
        level.playSound(null, shield.x, shield.y, shield.z, ModSounds.SHIELD_PARRY.get(), SoundSource.PLAYERS, 1.0F, 0.95F + random.nextFloat() * 0.1F);
        return true;
    }
}
