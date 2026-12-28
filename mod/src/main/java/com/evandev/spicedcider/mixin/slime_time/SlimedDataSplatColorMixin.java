package com.evandev.spicedcider.mixin.slime_time;

import com.evandev.spicedcider.compat.slimetime.SplatColor;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.supplementaries.common.entities.data.SlimedData;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("slime_time")
@IfModLoaded("supplementaries")
@Mixin(value = SlimedData.class, remap = false)
public class SlimedDataSplatColorMixin {

    @Inject(method = "setSlimedTicks(Lnet/minecraft/world/entity/LivingEntity;ILnet/mehvahdjukaar/supplementaries/common/entities/data/SlimedData$Type;)V", at = @At("HEAD"))
    private void spicedcider$splatColor(LivingEntity entity, int ticks, SlimedData.Type type, CallbackInfo ci) {
        if (ticks > 0 && !entity.level().isClientSide()) SplatColor.apply(entity);
    }
}
