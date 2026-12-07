package com.evandev.spicedcider.mixin.dimensionaltears;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.portal.DimensionTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.WeakHashMap;

@IfModLoaded("dimensional_tears")
@Mixin(targets = "com.ordana.dimensional_tears.util.TeleportHelper", remap = false)
public class TeleportHelperInstantRiftMixin {
    @Unique
    private static final int spicedcider$GRACE_TICKS = 10;
    @Unique
    private static final ResourceLocation spicedcider$RIFTING = ResourceLocation.fromNamespaceAndPath("dimensional_tears", "rifting");
    @Unique
    private static final Map<Entity, Integer> spicedcider$instantTeleports = new WeakHashMap<>();

    @Inject(method = "tryDelegateTeleportationToRiftingEffect", at = @At("HEAD"), cancellable = true)
    private static void spicedcider$skipAfterInstant(ServerLevel level, Entity entity, boolean submerged, ItemStack stack, CallbackInfo ci) {
        Integer tick = spicedcider$instantTeleports.get(entity);
        if (tick != null && level.getServer().getTickCount() - tick < spicedcider$GRACE_TICKS) ci.cancel();
    }

    @WrapOperation(
            method = "tryDelegateTeleportationToRiftingEffect",
            at = @At(value = "INVOKE", target = "Lcom/ordana/dimensional_tears/util/TeleportHelper;teleportEntity(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/portal/DimensionTransition;)V")
    )
    private static void spicedcider$clearRifting(ServerLevel level, Entity entity, DimensionTransition transition, Operation<Void> original) {
        spicedcider$instantTeleports.put(entity, level.getServer().getTickCount());
        if (entity instanceof LivingEntity living) {
            BuiltInRegistries.MOB_EFFECT.getHolder(spicedcider$RIFTING).ifPresent(living::removeEffect);
        }
        original.call(level, entity, transition);
    }
}
