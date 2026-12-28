package com.evandev.spicedcider.compat.boatload.client;

import com.evandev.spicedcider.compat.boatload.VehicleCushions;
import com.evandev.spicedcider.entities.vehicle.HitchedVehicle;
import com.evandev.spicedcider.entities.vehicle.VehicleKind;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.entity.vehicle.VehicleEntity;

public class VehicleCushionRenderer {
    private static final ModelPart BED = bake(CubeListBuilder.create().texOffs(-32, 0).addBox(-8.0F, 12.0F, -16.0F, 16.0F, 1.0F, 32.0F), 64, 64);
    private static final ModelPart WAGON_BED = bake(CubeListBuilder.create().texOffs(-54, 0).addBox(-11.0F, 13.0F, -27.0F, 22.0F, 1.0F, 54.0F), 64, 64);
    private static final ModelPart MINECART = bake(CubeListBuilder.create().texOffs(14, 14).addBox(-8.0F, 1.0F, -6.0F, 16.0F, 1.0F, 12.0F), 64, 32);
    private static final float GROUND = 1.501F;

    private static ModelPart bake(CubeListBuilder cubes, int width, int height) {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("cushion", cubes, PartPose.ZERO);
        return LayerDefinition.create(mesh, width, height).bakeRoot();
    }

    public static void render(HitchedVehicle vehicle, PoseStack poseStack, MultiBufferSource buffers, int light) {
        if (!VehicleCushions.isLoaded() || vehicle.kind == VehicleKind.PLOW) return;
        Material material = CushionMaterials.of(vehicle);
        if (material == null) return;
        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -GROUND, 0.0F);
        draw(vehicle.kind == VehicleKind.WAGON ? WAGON_BED : BED, material, poseStack, buffers, light);
        poseStack.popPose();
    }

    public static void renderInMinecart(VehicleEntity minecart, PoseStack poseStack, MultiBufferSource buffers, int light) {
        Material material = CushionMaterials.ofMinecart(minecart);
        if (material != null) draw(MINECART, material, poseStack, buffers, light);
    }

    private static void draw(ModelPart cushion, Material material, PoseStack poseStack, MultiBufferSource buffers, int light) {
        cushion.render(poseStack, material.buffer(buffers, RenderType::entityCutout), light, OverlayTexture.NO_OVERLAY);
    }
}
