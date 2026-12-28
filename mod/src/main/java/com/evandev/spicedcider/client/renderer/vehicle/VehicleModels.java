package com.evandev.spicedcider.client.renderer.vehicle;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

import java.util.EnumSet;
import java.util.Set;

public class VehicleModels {

    public static LayerDefinition cart() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeListBuilder body = longBed(-9.0F)
                .texOffs(0, 53).addBox(-9.0F, -20.0F, -17.0F, 0.0F, 2.0F, 34.0F, Set.of(Direction.WEST))
                .texOffs(0, 53).addBox(9.0F, -20.0F, -17.0F, 0.0F, 2.0F, 34.0F, Set.of(Direction.WEST));
        addBody(root, body, -9.0F, 0.0F);
        addShafts(root, -16.0F, -37.0F, 64, 0, 108, 0, 90, 50);
        addWheels(root, "", 7.0F, 0.0F, 16.0F, 13.0F, 0, 79);
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition wagon() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeListBuilder body = CubeListBuilder.create()
                .texOffs(0, 0).addBox(-11.0F, -10.0F, -27.0F, 22.0F, 2.0F, 54.0F)
                .texOffs(0, 56).addBox(-13.0F, -17.0F, -29.0F, 2.0F, 9.0F, 58.0F)
                .texOffs(0, 56).mirror().addBox(11.0F, -17.0F, -29.0F, 2.0F, 9.0F, 58.0F).mirror(false)
                .texOffs(0, 60).addBox(-11.0F, -17.0F, -29.0F, 22.0F, 9.0F, 2.0F)
                .texOffs(0, 72).addBox(-11.0F, -17.0F, 27.0F, 22.0F, 9.0F, 2.0F)
                .texOffs(0, 124).addBox(-13.0F, -39.0F, -29.0F, 2.0F, 22.0F, 58.0F)
                .texOffs(0, 124).mirror().addBox(11.0F, -39.0F, -29.0F, 2.0F, 22.0F, 58.0F).mirror(false)
                .texOffs(88, 196).addBox(-13.0F, -41.0F, -29.0F, 26.0F, 2.0F, 58.0F);
        for (float z : new float[]{-20.0F, 20.0F}) {
            body.texOffs(30, 0).addBox(-11.0F, -8.0F, z - 3.0F, 4.0F, 5.0F, 6.0F)
                    .texOffs(30, 0).mirror().addBox(7.0F, -8.0F, z - 3.0F, 4.0F, 5.0F, 6.0F).mirror(false);
        }
        root.addOrReplaceChild("body", body, PartPose.offset(0.0F, 24.0F, 0.0F));
        addShafts(root, -15.0F, -48.0F, 154, 0, 200, 0, 200, 20);
        addWheels(root, "front_", 6.0F, -20.0F, 19.0F, 16.0F, 128, 124);
        addWheels(root, "", 6.0F, 20.0F, 19.0F, 16.0F, 128, 124);
        return LayerDefinition.create(mesh, 256, 256);
    }

    public static LayerDefinition plow() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeListBuilder body = CubeListBuilder.create()
                .texOffs(16, 16).addBox(-8.0F, -11.0F, -7.0F, 16.0F, 2.0F, 16.0F)
                .texOffs(18, 34).addBox(-10.0F, -18.0F, -9.0F, 2.0F, 9.0F, 18.0F)
                .texOffs(18, 34).mirror().addBox(8.0F, -18.0F, -9.0F, 2.0F, 9.0F, 18.0F).mirror(false)
                .texOffs(0, 34).addBox(-8.0F, -18.0F, -9.0F, 16.0F, 9.0F, 2.0F)
                .texOffs(0, 92).addBox(-3.0F, -12.0F, 8.0F, 6.0F, 4.0F, 2.0F)
                .texOffs(16, 92).addBox(-2.0F, -11.0F, 10.0F, 4.0F, 2.0F, 4.0F)
                .texOffs(0, 88).addBox(-19.0F, -11.0F, 14.0F, 38.0F, 2.0F, 2.0F);
        addBody(root, body, -9.0F, 0.0F);
        addShafts(root, -16.0F, -28.0F, 64, 0, 108, 0, 90, 50);
        addWheels(root, "", 7.0F, 0.0F, 16.0F, 13.0F, 0, 79);
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static CubeListBuilder longBed(float bottom) {
        return CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8.0F, bottom - 2.0F, -16.0F, 16.0F, 2.0F, 32.0F)
                .texOffs(0, 34).addBox(-10.0F, bottom - 9.0F, -18.0F, 2.0F, 9.0F, 36.0F)
                .texOffs(0, 34).mirror().addBox(8.0F, bottom - 9.0F, -18.0F, 2.0F, 9.0F, 36.0F).mirror(false)
                .texOffs(0, 34).addBox(-8.0F, bottom - 9.0F, -18.0F, 16.0F, 9.0F, 2.0F)
                .texOffs(0, 45).addBox(-8.0F, bottom - 9.0F, 16.0F, 16.0F, 9.0F, 2.0F);
    }

    private static void addBody(PartDefinition root, CubeListBuilder body, float bottom, float... axles) {
        for (float z : axles) {
            body.texOffs(40, 32).addBox(-8.0F, bottom, z - 3.0F, 4.0F, 5.0F, 6.0F)
                    .texOffs(40, 32).mirror().addBox(4.0F, bottom, z - 3.0F, 4.0F, 5.0F, 6.0F).mirror(false);
        }
        root.addOrReplaceChild("body", body, PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void addShafts(PartDefinition root, float top, float tip, int shaftU, int shaftV, int strapU, int strapV, int barU, int barV) {
        root.addOrReplaceChild("shafts", CubeListBuilder.create()
                        .texOffs(shaftU, shaftV).addBox(-7.0F, top, tip, 2.0F, 4.0F, 19.0F)
                        .texOffs(shaftU, shaftV).mirror().addBox(5.0F, top, tip, 2.0F, 4.0F, 19.0F).mirror(false),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        root.addOrReplaceChild("harness", CubeListBuilder.create()
                        .texOffs(strapU, strapV).addBox(-8.0F, -24.0F, tip, 1.0F, 11.0F, 3.0F)
                        .texOffs(strapU, strapV).addBox(7.0F, -24.0F, tip, 1.0F, 11.0F, 3.0F)
                        .texOffs(barU, barV).addBox(-8.0F, -25.0F, tip, 16.0F, 1.0F, 3.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void addWheels(PartDefinition root, String prefix, float radius, float z, float axle, float spread, int axleU, int axleV) {
        float y = 24.0F - radius;
        root.addOrReplaceChild(prefix + "axle", CubeListBuilder.create()
                .texOffs(axleU, axleV).addBox(-axle, -2.0F, -2.0F, axle * 2.0F, 4.0F, 4.0F), PartPose.offset(0.0F, y, z));
        addWheel(root, prefix + "wheel_left", radius, spread, y, z, false);
        addWheel(root, prefix + "wheel_right", radius, -spread, y, z, true);
    }

    private static void addWheel(PartDefinition root, String name, float radius, float x, float y, float z, boolean mirror) {
        float size = radius * 2.0F;
        int s = (int) size;
        root.addOrReplaceChild(name, CubeListBuilder.create().mirror(mirror)
                .texOffs(0, 2).addBox(-1.0F, 2.0F - radius, -radius, 2.0F, size - 4.0F, size)
                .texOffs(2, 4).addBox(-1.0F, -radius, 2.0F - radius, 2.0F, 2.0F, size - 4.0F, EnumSet.of(Direction.WEST, Direction.NORTH))
                .texOffs(6, 4).addBox(-1.0F, -radius, 2.0F - radius, 2.0F, 2.0F, size - 4.0F, EnumSet.of(Direction.EAST, Direction.SOUTH, Direction.DOWN))
                .texOffs(2, s + 2).addBox(-1.0F, radius - 2.0F, 2.0F - radius, 2.0F, 2.0F, size - 4.0F, EnumSet.of(Direction.WEST, Direction.NORTH, Direction.UP))
                .texOffs(6, s + 2).addBox(-1.0F, radius - 2.0F, 2.0F - radius, 2.0F, 2.0F, size - 4.0F, EnumSet.of(Direction.EAST, Direction.SOUTH)), PartPose.offset(x, y, z));
    }
}
