package com.evandev.spicedcider.mixin.tide;

import com.evandev.spicedcider.compat.tide.TideHookEffects;
import com.li64.tide.data.minigame.FishCatchMinigame;
import com.li64.tide.registries.entities.misc.fishing.TideFishingHook;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@IfModLoaded("tide")
@Mixin(value = FishCatchMinigame.class, remap = false)
public abstract class FishCatchMinigameMixin {

    @Unique
    private static final Map<UUID, Integer> SPICEDCIDER$FINISH_TICKS = new ConcurrentHashMap<>();

    @Shadow
    private TideFishingHook hook;

    @Shadow
    @Final
    private ServerPlayer player;

    @Shadow
    public abstract void onWin(boolean perfectCatch);

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lcom/li64/tide/network/messages/MinigameClientMsg;<init>(BBBFF)V"), index = 3)
    private float spicedcider$hookArea(float area) {
        return TideHookEffects.minigameArea(this.hook, area);
    }

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lcom/li64/tide/network/messages/MinigameClientMsg;<init>(BBBFF)V"), index = 4)
    private float spicedcider$hookSpeed(float speed) {
        return TideHookEffects.minigameSpeed(this.hook, speed);
    }

    @WrapMethod(method = "onFail")
    private void spicedcider$featherlightFail(Operation<Void> original) {
        if (TideHookEffects.keepsFish(this.hook)) this.onWin(false);
        else original.call();
    }

    @WrapMethod(method = "onTimeout")
    private void spicedcider$featherlightTimeout(Operation<Void> original) {
        if (TideHookEffects.keepsFish(this.hook)) this.onWin(false);
        else original.call();
    }

    @Inject(method = "onFinish", at = @At("TAIL"))
    private void spicedcider$recordFinishTick(CallbackInfo ci) {
        if (this.player != null) SPICEDCIDER$FINISH_TICKS.put(this.player.getUUID(), this.player.server.getTickCount());
    }

    @ModifyReturnValue(method = "delayActive", at = @At("RETURN"))
    private static boolean spicedcider$sameClickOnly(boolean original, ServerPlayer player) {
        if (!original) return false;
        Integer tick = SPICEDCIDER$FINISH_TICKS.get(player.getUUID());
        return tick != null && player.server.getTickCount() - tick <= 1;
    }
}
