package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.content.handler.ThunderstormSleepEvents;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.BedSleepingProblem.class)
public abstract class BedSleepingProblemMessageMixin {

    @ModifyReturnValue(method = "getMessage", at = @At("RETURN"))
    private Component spicedcider$onlyAtNight(Component original) {
        if ((Object) this != Player.BedSleepingProblem.NOT_POSSIBLE_NOW || !ThunderstormSleepEvents.enabled()) return original;
        return Component.translatable("message.spicedcider.sleep_only_at_night");
    }
}
