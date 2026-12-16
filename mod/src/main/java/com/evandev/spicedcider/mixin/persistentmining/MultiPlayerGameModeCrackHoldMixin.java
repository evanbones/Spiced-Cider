package com.evandev.spicedcider.mixin.persistentmining;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("persistent_mining")
@Mixin(value = MultiPlayerGameMode.class, priority = 1500)
public abstract class MultiPlayerGameModeCrackHoldMixin {
    @Unique
    private static final int HOLD_TICKS = 6;

    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    private BlockPos destroyBlockPos;

    @Shadow
    private boolean isDestroying;

    @Unique
    private BlockPos spicedcider$heldPos;

    @Unique
    private int spicedcider$heldTicks;

    @Shadow
    public abstract int getDestroyStage();

    @WrapOperation(method = "stopDestroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;destroyBlockProgress(ILnet/minecraft/core/BlockPos;I)V"))
    private void spicedcider$holdCrackOnRelease(ClientLevel level, int breakerId, BlockPos pos, int stage, Operation<Void> original) {
        if (stage < 0) {
            this.spicedcider$heldPos = pos.immutable();
            this.spicedcider$heldTicks = HOLD_TICKS;
            return;
        }
        original.call(level, breakerId, pos, stage);
    }

    @Inject(method = "startDestroyBlock", at = @At("TAIL"))
    private void spicedcider$showRestoredCrack(BlockPos pos, Direction face, CallbackInfoReturnable<Boolean> cir) {
        if (!this.isDestroying || this.minecraft.level == null || this.minecraft.player == null) return;
        int stage = this.getDestroyStage();
        if (stage >= 0) this.minecraft.level.destroyBlockProgress(this.minecraft.player.getId(), this.destroyBlockPos, stage);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void spicedcider$releaseHeldCrack(CallbackInfo ci) {
        if (this.spicedcider$heldPos == null) return;
        if (this.isDestroying && this.destroyBlockPos.equals(this.spicedcider$heldPos)) {
            this.spicedcider$heldPos = null;
            return;
        }
        if (--this.spicedcider$heldTicks > 0) return;
        if (this.minecraft.level != null && this.minecraft.player != null) {
            this.minecraft.level.destroyBlockProgress(this.minecraft.player.getId(), this.spicedcider$heldPos, -1);
        }
        this.spicedcider$heldPos = null;
    }
}
