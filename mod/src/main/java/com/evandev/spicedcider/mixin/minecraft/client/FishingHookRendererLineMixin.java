package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.client.fishing.FishingLineSmoothing;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FishingHookRenderer.class)
public class FishingHookRendererLineMixin {

    @WrapOperation(method = "getPlayerHandPos", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getEyePosition(F)Lnet/minecraft/world/phys/Vec3;", ordinal = 0))
    private Vec3 spicedcider$followCamera(Player player, float partialTick, Operation<Vec3> original) {
        return FishingLineSmoothing.firstPerson(original.call(player, partialTick), player);
    }

    @WrapOperation(method = "getPlayerHandPos", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getEyePosition(F)Lnet/minecraft/world/phys/Vec3;", ordinal = 1))
    private Vec3 spicedcider$smoothCrouch(Player player, float partialTick, Operation<Vec3> original) {
        return FishingLineSmoothing.thirdPerson(original.call(player, partialTick), player, partialTick);
    }
}
