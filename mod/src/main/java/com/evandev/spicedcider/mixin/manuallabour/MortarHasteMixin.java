package com.evandev.spicedcider.mixin.manuallabour;

import com.evandev.spicedcider.util.HasteWork;
import com.evandev.spicedcider.util.WorkSpeed;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("manual_labour")
@Mixin(targets = "com.evandev.manual_labour.content.block.entity.AbstractMortarBlockEntity", remap = false)
public abstract class MortarHasteMixin implements WorkSpeed {
    @Unique
    private static final String SPICEDCIDER$SPEED_KEY = "spicedcider:WorkSpeed";

    @Shadow
    private Player activePlayer;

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

    @ModifyExpressionValue(method = {"attemptProcess", "completeProcess"},
            at = @At(value = "INVOKE", target = "Lcom/evandev/manual_labour/recipe/MortarProcess;processingTime()I"))
    private int spicedcider$hasteGrinding(int ticks) {
        this.spicedcider$speed = HasteWork.speed(this.activePlayer);
        return HasteWork.scaledTicks(ticks, this.activePlayer);
    }

    @Inject(method = "write", at = @At("TAIL"))
    private void spicedcider$syncSpeed(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        if (clientPacket && this.spicedcider$speed != 1.0F) tag.putFloat(SPICEDCIDER$SPEED_KEY, this.spicedcider$speed);
    }

    @Inject(method = "read", at = @At("TAIL"))
    private void spicedcider$readSpeed(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        if (clientPacket) this.spicedcider$speed = tag.contains(SPICEDCIDER$SPEED_KEY) ? tag.getFloat(SPICEDCIDER$SPEED_KEY) : 1.0F;
    }
}
