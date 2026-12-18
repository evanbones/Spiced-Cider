package com.evandev.spicedcider.mixin.connectiblechains;

import com.evandev.connectiblechains.client.ClientInitializer;
import com.evandev.connectiblechains.client.render.entity.ChainKnotEntityRenderer;
import com.evandev.connectiblechains.client.render.entity.model.ChainKnotEntityModel;
import com.evandev.connectiblechains.client.render.entity.state.ChainKnotEntityRenderState;
import com.evandev.connectiblechains.entity.ChainKnotEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.model.LeashKnotModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.item.Item;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded(value = "connectiblechains", minVersion = "2.6.0")
@Mixin(targets = "com.evandev.connectiblechains.client.render.entity.ChainKnotEntityRenderer", remap = false)
public class ChainKnotRendererLeadKnotMixin {
    @Unique
    private static final RenderType spicedcider$LEAD_KNOT = RenderType.entityCutout(ResourceLocation.withDefaultNamespace("textures/entity/lead_knot.png"));

    @Unique
    private LeashKnotModel<LeashFenceKnotEntity> spicedcider$leashKnot;

    @Unique
    private boolean spicedcider$drawingLead;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void spicedcider$bakeLeashKnot(EntityRendererProvider.Context context, CallbackInfo ci) {
        this.spicedcider$leashKnot = new LeashKnotModel<>(context.bakeLayer(ModelLayers.LEASH_KNOT));
    }

    @WrapOperation(method = "render(Lcom/evandev/connectiblechains/entity/ChainKnotEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lcom/evandev/connectiblechains/client/render/entity/ChainKnotEntityRenderer;getKnotRenderType(Lnet/minecraft/world/item/Item;)Lnet/minecraft/client/renderer/RenderType;"))
    private RenderType spicedcider$leadKnotRenderType(ChainKnotEntityRenderer renderer, Item item, Operation<RenderType> original) {
        ResourceLocation texture = ClientInitializer.getInstance().getChainTextureManager().getKnotTexture(item);
        spicedcider$drawingLead = texture.getNamespace().equals("connectiblechains") && texture.getPath().endsWith("/lead_knot.png");
        return spicedcider$drawingLead ? spicedcider$LEAD_KNOT : original.call(renderer, item);
    }

    @WrapOperation(method = "render(Lcom/evandev/connectiblechains/entity/ChainKnotEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lcom/evandev/connectiblechains/client/render/entity/model/ChainKnotEntityModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"))
    private void spicedcider$leadKnotModel(ChainKnotEntityModel<?> model, PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color, Operation<Void> original, @Local(argsOnly = true) ChainKnotEntity knot, @Local ChainKnotEntityRenderState state) {
        if (!spicedcider$drawingLead || spicedcider$leashKnot == null) {
            original.call(model, poseStack, consumer, light, overlay, color);
            return;
        }
        if (!knot.level().getEntitiesOfClass(LeashFenceKnotEntity.class, new AABB(knot.blockPosition())).isEmpty()) return;
        float fit = spicedcider$fitScale(knot, state.attachedFace) / state.knotScaleXZ;
        poseStack.pushPose();
        poseStack.scale(fit, 1.0F, fit);
        poseStack.translate(0.0F, state.attachedFace.getAxis() == Direction.Axis.Y ? -0.875F : spicedcider$alongPost(poseStack, knot, state.attachedFace.getAxis()), 0.0F);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        spicedcider$leashKnot.renderToBuffer(poseStack, consumer, light, overlay);
        poseStack.popPose();
    }

    @Unique
    private static float spicedcider$alongPost(PoseStack poseStack, ChainKnotEntity knot, Direction.Axis axis) {
        Vector4f up = poseStack.last().pose().transform(new Vector4f(0.0F, 1.0F, 0.0F, 0.0F));
        float sign = Math.signum((float) axis.choose(up.x(), up.y(), up.z()));
        double offset = axis.choose(knot.getX(), knot.getY(), knot.getZ()) - (knot.blockPosition().get(axis) + 0.5);
        return (float) (-sign * offset) - 0.75F;
    }

    @Unique
    private static float spicedcider$fitScale(ChainKnotEntity knot, Direction face) {
        VoxelShape shape = knot.level().getBlockState(knot.blockPosition()).getShape(knot.level(), knot.blockPosition());
        if (shape.isEmpty()) return 1.0F;
        double x = knot.getX() - knot.blockPosition().getX() - face.getStepX() * 0.3;
        double y = knot.getY() - knot.blockPosition().getY() - face.getStepY() * 0.3;
        double z = knot.getZ() - knot.blockPosition().getZ() - face.getStepZ() * 0.3;
        AABB point = new AABB(x - 0.05, y - 0.05, z - 0.05, x + 0.05, y + 0.05, z + 0.05);
        AABB box = shape.toAabbs().stream().filter(b -> b.intersects(point)).findFirst().orElse(shape.bounds());
        double size = switch (face.getAxis()) {
            case Y -> Math.min(box.getXsize(), box.getZsize());
            case Z -> Math.min(box.getXsize(), box.getYsize());
            case X -> Math.min(box.getYsize(), box.getZsize());
        };
        return (float) Math.max(1.0, Math.min(2.5, (size + 0.0625) / 0.375));
    }
}
