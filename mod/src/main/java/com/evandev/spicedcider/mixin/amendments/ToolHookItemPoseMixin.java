package com.evandev.spicedcider.mixin.amendments;

import com.evandev.spicedcider.registry.ModTags;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.amendments.client.renderers.ToolHookTileRenderer;
import net.mehvahdjukaar.amendments.common.tile.ToolHookBlockTile;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("amendments")
@Mixin(ToolHookTileRenderer.class)
public abstract class ToolHookItemPoseMixin {
    private static final String RENDER = "render(Lnet/mehvahdjukaar/amendments/common/tile/ToolHookBlockTile;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V";

    @ModifyExpressionValue(method = RENDER, at = @At(value = "CONSTANT", args = "floatValue=225.0"))
    private float spicedcider$flip(float angle, ToolHookBlockTile tile) {
        ItemStack stack = tile.getDisplayedItem();
        if (stack.is(ModTags.Items.TOOL_HOOK_UPRIGHT)) return 0.0F;
        return stack.is(ModTags.Items.TOOL_HOOK_FLIPPED) ? angle + 180.0F : angle;
    }

    @ModifyExpressionValue(method = RENDER, at = @At(value = "CONSTANT", args = "floatValue=0.0625"))
    private float spicedcider$center(float offset, ToolHookBlockTile tile) {
        ItemStack stack = tile.getDisplayedItem();
        return stack.is(ModTags.Items.TOOL_HOOK_CENTERED) || stack.is(ModTags.Items.TOOL_HOOK_UPRIGHT) ? 0.0F : offset;
    }

    @WrapOperation(method = RENDER, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V"))
    private void spicedcider$upright(ItemRenderer renderer, ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack pose, MultiBufferSource buffer, int light, int overlay, BakedModel model, Operation<Void> original) {
        if (stack.is(ModTags.Items.TOOL_HOOK_UPRIGHT)) {
            pose.translate(0.0F, -0.33F, 0.2F);
            context = ItemDisplayContext.FIXED;
        }
        original.call(renderer, stack, context, leftHand, pose, buffer, light, overlay, model);
    }
}
