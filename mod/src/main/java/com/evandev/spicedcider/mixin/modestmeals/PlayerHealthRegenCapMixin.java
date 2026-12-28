package com.evandev.spicedcider.mixin.modestmeals;

import com.evandev.spicedcider.content.food.hunger.Hunger;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("modest_meals")
@Mixin(targets = "com.evandev.modest_meals.regen.PlayerHealthRegen", remap = false)
public class PlayerHealthRegenCapMixin {
    @Shadow
    @Final
    private Player player;

    @ModifyReturnValue(method = "hasHealthRoom", at = @At("RETURN"))
    private boolean spicedcider$hungerRoom(boolean room) {
        return Hunger.enabled() ? Hunger.hasRoom(player) : room;
    }

    @Inject(method = "addHealth", at = @At("HEAD"), cancellable = true)
    private void spicedcider$fillHunger(float points, int digestTicks, String foodId, CallbackInfo ci) {
        if (!Hunger.enabled()) return;
        ci.cancel();
        if (!player.level().isClientSide()) Hunger.feed(player, points, foodId);
    }
}
