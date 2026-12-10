package com.evandev.spicedcider.mixin.nomansland;

import com.evandev.spicedcider.compat.nomansland.GooseTemptation;
import com.farcr.nomansland.common.entity.goose.Goose;
import com.farcr.nomansland.common.entity.goose.GooseAI;
import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.datafixers.util.Pair;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.CountDownCooldownTicks;
import net.minecraft.world.entity.ai.behavior.FollowTemptation;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("nomansland")
@Mixin(value = GooseAI.class, remap = false)
public class GooseTemptationMixin {
    @Shadow
    @Final
    private static ImmutableList<SensorType<? extends Sensor<? super Goose>>> SENSOR_TYPES;

    @Shadow
    @Final
    private static ImmutableList<MemoryModuleType<?>> MEMORY_TYPES;

    @WrapMethod(method = "brainProvider")
    private static Brain.Provider<Goose> spicedcider$addTemptation(Operation<Brain.Provider<Goose>> original) {
        ImmutableList<MemoryModuleType<?>> memories = ImmutableList.<MemoryModuleType<?>>builder().addAll(MEMORY_TYPES)
                .add(MemoryModuleType.TEMPTING_PLAYER, MemoryModuleType.TEMPTATION_COOLDOWN_TICKS, MemoryModuleType.IS_TEMPTED)
                .build();
        ImmutableList<SensorType<? extends Sensor<? super Goose>>> sensors = ImmutableList.<SensorType<? extends Sensor<? super Goose>>>builder()
                .addAll(SENSOR_TYPES).add(GooseTemptation.GOOSE_TEMPTATIONS.get()).build();
        return Brain.provider(memories, sensors);
    }

    @Inject(method = "initCoreActivity", at = @At("TAIL"))
    private static void spicedcider$countDownTemptation(Brain<Goose> brain, CallbackInfo ci) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of(new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS)));
    }

    @Inject(method = "initIdleActivity", at = @At("TAIL"))
    private static void spicedcider$followTemptation(Brain<Goose> brain, CallbackInfo ci) {
        brain.addActivity(Activity.IDLE, ImmutableList.of(Pair.of(0, new FollowTemptation(entity -> 1.25F))));
    }
}
