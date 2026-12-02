package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.goals.RetrieveTridentGoal;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrownTrident.class)
public abstract class ThrownTridentDrownedLoyaltyMixin extends AbstractArrow {

    @Shadow
    @Final
    private static EntityDataAccessor<Byte> ID_LOYALTY;

    protected ThrownTridentDrownedLoyaltyMixin(EntityType<? extends AbstractArrow> type, Level level) {
        super(type, level);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void spicedcider$noLoyaltyForDrowned(CallbackInfo ci) {
        if (this.level().isClientSide || this.entityData.get(ID_LOYALTY) == 0) return;
        if (this.getOwner() instanceof Drowned && RetrieveTridentGoal.enabled()) this.entityData.set(ID_LOYALTY, (byte) 0);
    }
}
