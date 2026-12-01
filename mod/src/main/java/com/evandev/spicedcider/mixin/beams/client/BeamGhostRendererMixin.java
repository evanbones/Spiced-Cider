package com.evandev.spicedcider.mixin.beams.client;

import com.evandev.spicedcider.compat.beams.BeamCollisionIndex;
import com.evandev.spicedcider.compat.beams.client.BeamGhostRenderType;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.syl.beams.client.renderer.beam.BeamGhostRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("beams")
@Mixin(value = BeamGhostRenderer.class, remap = false)
public class BeamGhostRendererMixin {

    @ModifyExpressionValue(method = "onRenderLevelStage", at = @At(value = "FIELD", target = "Lnet/neoforged/neoforge/client/event/RenderLevelStageEvent$Stage;AFTER_TRANSLUCENT_BLOCKS:Lnet/neoforged/neoforge/client/event/RenderLevelStageEvent$Stage;"))
    private static RenderLevelStageEvent.Stage spicedcider$beforeWater(RenderLevelStageEvent.Stage stage) {
        return RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES;
    }

    @ModifyExpressionValue(method = "onRenderLevelStage", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderType;translucent()Lnet/minecraft/client/renderer/RenderType;", remap = true))
    private static RenderType spicedcider$ghostType(RenderType type) {
        return BeamGhostRenderType.TYPE;
    }

    @WrapOperation(method = "onRenderLevelStage", at = @At(value = "INVOKE", target = "Lcom/syl/beams/client/renderer/beam/BeamPrismRenderer;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;IIII)V"))
    private static void spicedcider$tintObstructed(PoseStack poseStack, VertexConsumer consumer, Vec3 start, Vec3 end, Vec3 offset, BlockAndTintGetter level, TextureAtlasSprite sprite, int r, int g, int b, int a, Operation<Void> original) {
        if (level instanceof Level world && BeamCollisionIndex.obstructedBetween(world, start, end)) {
            original.call(poseStack, consumer, start, end, offset, level, sprite, 255, 70, 70, a);
            return;
        }
        original.call(poseStack, consumer, start, end, offset, level, sprite, r, g, b, a);
    }
}
