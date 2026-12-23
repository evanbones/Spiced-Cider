package com.evandev.spicedcider.mixin.manuallabour;

import com.evandev.manual_labour.compat.create.BasinStirClientState;
import com.evandev.spicedcider.util.WorkSpeed;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("manual_labour")
@Mixin(BasinStirClientState.StirState.class)
public class StirStateHasteMixin implements WorkSpeed {
    @Unique
    private float spicedcider$speed = 1.0F;

    @Override
    public float spicedcider$workSpeed() {
        return this.spicedcider$speed;
    }

    @Override
    public void spicedcider$setWorkSpeed(float speed) {
        this.spicedcider$speed = speed;
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lcom/evandev/manual_labour/compat/create/BasinStirClientState;getStirSpeed()F"))
    private float spicedcider$hasteStir(float stirSpeed) {
        return stirSpeed * this.spicedcider$speed;
    }
}
