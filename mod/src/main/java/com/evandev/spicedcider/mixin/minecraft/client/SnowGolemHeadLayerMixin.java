package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.content.entity.HeadedSnowGolem;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.layers.SnowGolemHeadLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SnowGolemHeadLayer.class)
public abstract class SnowGolemHeadLayerMixin {
    @Unique
    private static final double SPICEDCIDER$SMALL_HEAD_SIZE = 0.8;

    @Shadow
    @Final
    private BlockRenderDispatcher blockRenderer;

    @WrapOperation(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/animal/SnowGolem;FFFFFF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V"))
    private void spicedcider$fitSpriteHeads(ItemRenderer renderer, LivingEntity golem, ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack poseStack, MultiBufferSource buffer, Level level, int light, int overlay, int seed, Operation<Void> original) {
        BlockState state = ((HeadedSnowGolem) golem).spicedcider$head().defaultBlockState();
        VoxelShape shape = state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
        if (shape.isEmpty() || renderer.getModel(stack, level, golem, seed).isGui3d()) {
            original.call(renderer, golem, stack, context, leftHand, poseStack, buffer, level, light, overlay, seed);
            return;
        }
        AABB bounds = shape.bounds();
        float scale = (float) (SPICEDCIDER$SMALL_HEAD_SIZE / Math.max(bounds.getYsize(), Math.max(bounds.getXsize(), bounds.getZsize())));
        Vec3 center = bounds.getCenter();
        poseStack.translate(0.0, -0.5, 0.0);
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-center.x, -bounds.minY, -center.z);
        this.blockRenderer.renderSingleBlock(state, poseStack, buffer, light, overlay);
    }

    @ModifyExpressionValue(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/animal/SnowGolem;FFFFFF)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/Blocks;CARVED_PUMPKIN:Lnet/minecraft/world/level/block/Block;"))
    private Block spicedcider$wornHead(Block original, PoseStack poseStack, MultiBufferSource buffer, int light, SnowGolem golem) {
        return ((HeadedSnowGolem) golem).spicedcider$head();
    }
}
