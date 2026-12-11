package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.client.CrucibleTargeting;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GameRenderer.class)
public class GameRendererCrucibleTargetMixin {
    @ModifyExpressionValue(method = "pick(Lnet/minecraft/world/entity/Entity;DDF)Lnet/minecraft/world/phys/HitResult;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;pick(DFZ)Lnet/minecraft/world/phys/HitResult;"))
    private HitResult spicedcider$targetSeatedCrucible(HitResult original, Entity entity, double blockInteractionRange, double entityInteractionRange, float partialTick) {
        return CrucibleTargeting.retarget(entity, original, Math.max(blockInteractionRange, entityInteractionRange), partialTick);
    }
}
