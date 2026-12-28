package com.evandev.spicedcider.mixin.slime_time.client;

import com.evandev.spicedcider.client.slime.DyedSplatRenderType;
import com.evandev.spicedcider.compat.slimetime.SplatColor;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.layers.SlimedLayer;
import net.mehvahdjukaar.supplementaries.common.entities.data.SlimedData;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("slime_time")
@IfModLoaded("supplementaries")
@Mixin(value = SlimedLayer.class, remap = false)
public class SlimedLayerColorMixin {

    @WrapOperation(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V", at = @At(value = "INVOKE", target = "Lnet/mehvahdjukaar/supplementaries/client/renderers/SlimedRenderTypes;get(IILnet/mehvahdjukaar/supplementaries/common/entities/data/SlimedData$Type;)Lnet/minecraft/client/renderer/RenderType;"))
    private RenderType spicedcider$splatType(int width, int height, SlimedData.Type type, Operation<RenderType> original, @Local(argsOnly = true) LivingEntity entity) {
        if (type != SlimedData.Type.SLIME || SplatColor.get(entity) == SplatColor.DEFAULT) return original.call(width, height, type);
        return DyedSplatRenderType.get(width, height);
    }

    @WrapOperation(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/FastColor$ARGB32;color(IIII)I"))
    private int spicedcider$splatColor(int alpha, int red, int green, int blue, Operation<Integer> original, @Local(argsOnly = true) LivingEntity entity, @Local SlimedData data) {
        int color = SplatColor.get(entity);
        if (data.getType() != SlimedData.Type.SLIME || color == SplatColor.DEFAULT) return original.call(alpha, red, green, blue);
        return original.call(alpha, FastColor.ARGB32.red(color), FastColor.ARGB32.green(color), FastColor.ARGB32.blue(color));
    }
}
