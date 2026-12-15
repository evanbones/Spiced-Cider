package com.evandev.spicedcider.mixin.slime_time;

import cc.cassian.slime.api.SlimeEntity;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("slime_time")
@Mixin(Entity.class)
public abstract class SlimyWaterLandingMixin {

    @Shadow
    protected boolean wasTouchingWater;

    @Shadow
    public float fallDistance;

    @Shadow
    public abstract Level level();

    @Shadow
    public abstract void resetFallDistance();

    @Inject(method = "updateInWaterStateAndDoWaterCurrentPushing", at = @At("HEAD"))
    private void spicedcider$slimyWaterLanding(CallbackInfo ci) {
        if (this.wasTouchingWater || this.fallDistance <= 0.0F) return;
        Entity self = (Entity) (Object) this;
        if (!(self instanceof LivingEntity) || ((SlimeEntity) self).slime$getEntityBounciness() <= 0.0) return;
        if (this.level().getFluidState(self.blockPosition()).is(FluidTags.WATER)) {
            this.resetFallDistance();
        }
    }
}
