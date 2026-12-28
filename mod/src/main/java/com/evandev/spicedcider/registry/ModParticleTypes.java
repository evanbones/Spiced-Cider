package com.evandev.spicedcider.registry;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModParticleTypes {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, SpicedCider.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> CLEAVER_SWEEP = PARTICLE_TYPES.register("cleaver_sweep",
            () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> WHITE_VENT_SMOKE = PARTICLE_TYPES.register("white_vent_smoke",
            () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BLACK_VENT_SMOKE = PARTICLE_TYPES.register("black_vent_smoke",
            () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> THERMAL_STEAM = PARTICLE_TYPES.register("thermal_steam",
            () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ERUPTION_SMOKE = PARTICLE_TYPES.register("eruption_smoke",
            () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ERUPTION_SOOT = PARTICLE_TYPES.register("eruption_soot",
            () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ERUPTION_ASH = PARTICLE_TYPES.register("eruption_ash",
            () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> LAVA_SPRAY = PARTICLE_TYPES.register("lava_spray",
            () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SULFUR_FIRE_FLAME = PARTICLE_TYPES.register("sulfur_fire_flame",
            () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SMALL_SULFUR_FIRE_FLAME = PARTICLE_TYPES.register("small_sulfur_fire_flame",
            () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> GOLDEN_DANDELION = PARTICLE_TYPES.register("golden_dandelion",
            () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SKULL_PIKE_ASH = PARTICLE_TYPES.register("skull_pike_ash",
            () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> WIND_MOTE = PARTICLE_TYPES.register("wind_mote",
            () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PANNING_SPARKLE = PARTICLE_TYPES.register("panning_sparkle",
            () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SKULL_PIKE_SPORE = PARTICLE_TYPES.register("skull_pike_spore",
            () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PARRY_FLASH = PARTICLE_TYPES.register("parry_flash",
            () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PARRY_SPARK = PARTICLE_TYPES.register("parry_spark",
            () -> new SimpleParticleType(true));
}
