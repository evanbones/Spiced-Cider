package com.evandev.spicedcider.client.renderer.vehicle;

import net.minecraft.util.Mth;
import com.evandev.spicedcider.entities.vehicle.VehicleKind;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class VehicleModel {
    private static final float GROUND = 1.501F;
    private static final float WHEEL_RADIUS = 9.0F;

    private final VehicleKind kind;
    private final ModelPart root;

    public VehicleModel(VehicleKind kind, ModelPart root) {
        this.kind = kind;
        this.root = root;
    }

    public void roll(float angle, float rest) {
        float radius = kind == VehicleKind.WAGON ? 6.0F : 7.0F;
        turn("wheel_left", radius, angle, rest);
        turn("wheel_right", radius, angle, rest);
        turn("axle", radius, angle, rest);
        turn("front_axle", radius, angle, rest);
        turn("front_wheel_left", radius, angle, rest);
        turn("front_wheel_right", radius, angle, rest);
    }

    private void turn(String wheel, float radius, float angle, float rest) {
        if (!root.hasChild(wheel)) return;
        float turned = angle * WHEEL_RADIUS / radius;
        float flat = Math.round(turned / Mth.HALF_PI) * Mth.HALF_PI;
        root.getChild(wheel).xRot = Mth.lerp(rest * rest * (3.0F - 2.0F * rest), turned, flat);
    }

    public void show(boolean shafts, boolean hitched) {
        root.getChild("shafts").visible = shafts && !hitched;
        root.getChild("harness").visible = false;
        if (root.hasChild("stand")) root.getChild("stand").visible = shafts && !hitched;
    }

    public void renderPart(String part, PoseStack poseStack, MultiBufferSource buffers, ResourceLocation texture, int light) {
        ModelPart piece = root.getChild(part);
        piece.visible = true;
        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -GROUND, 0.0F);
        piece.render(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    public void render(PoseStack poseStack, MultiBufferSource buffers, ResourceLocation texture, int light) {
        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -GROUND, 0.0F);
        root.render(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }
}
