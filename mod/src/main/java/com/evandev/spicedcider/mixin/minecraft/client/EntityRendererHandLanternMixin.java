package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.content.item.HandLanternItem;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderer.class)
public class EntityRendererHandLanternMixin {
    @WrapOperation(method = "getPackedLightCoords", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;getBlockLightLevel(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/BlockPos;)I"))
    private int spicedcider$litHandLantern(EntityRenderer<?> renderer, Entity entity, BlockPos pos, Operation<Integer> original) {
        return HandLanternItem.castsLight(entity) ? 15 : original.call(renderer, entity, pos);
    }
}
