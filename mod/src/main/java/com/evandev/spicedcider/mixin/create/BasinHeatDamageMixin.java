package com.evandev.spicedcider.mixin.create;

import com.evandev.spicedcider.compat.create.BasinHeatDamage;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("create")
@Mixin(Entity.class)
public abstract class BasinHeatDamageMixin {
    @Shadow
    protected boolean firstTick;

    @ModifyReturnValue(method = "isInLava", at = @At("RETURN"))
    private boolean spicedcider$hotBasinIsLava(boolean original) {
        return original || !this.firstTick && (Object) this instanceof LivingEntity living && BasinHeatDamage.isStandingInHotBasin(living);
    }
}
