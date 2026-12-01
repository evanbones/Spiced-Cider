package com.evandev.spicedcider.mixin.jade;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("jade")
@Mixin(targets = "snownee.jade.impl.EntityAccessorImpl", remap = false)
public class JadeEntityDataRangeMixin {

    @WrapOperation(method = "lambda$handleRequest$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;entityInteractionRange()D"))
    private static double spicedcider$spyglassRange(ServerPlayer player, Operation<Double> original) {
        return Math.max(original.call(player), 64.0);
    }
}
