package com.evandev.spicedcider.mixin.embersandicicles;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("embers_and_icicles")
@Mixin(targets = "cc.cassian.effects.entity.IceBall")
public class IceBallClientEffectMixin {

    @WrapOperation(method = "onHitEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z"))
    private boolean spicedcider$freezeOnServer(LivingEntity target, MobEffectInstance effect, Operation<Boolean> original) {
        return !target.level().isClientSide() && original.call(target, effect);
    }
}
