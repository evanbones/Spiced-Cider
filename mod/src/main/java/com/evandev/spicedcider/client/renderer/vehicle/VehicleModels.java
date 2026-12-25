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
        addShafts(root, -16.0F, -37.0F);
        addWheels(root, "", 7.0F, 0.0F, 0, 79);
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition wagon() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeListBuilder body = longBed(-8.0F)
                .texOffs(0, 128).addBox(-10.0F, -39.0F, -18.0F, 2.0F, 22.0F, 36.0F)
                .texOffs(0, 128).mirror().addBox(8.0F, -39.0F, -18.0F, 2.0F, 22.0F, 36.0F).mirror(false)
                .texOffs(0, 79).addBox(-10.0F, -41.0F, -18.0F, 20.0F, 2.0F, 36.0F);
        addBody(root, body, -8.0F, -13.0F, 13.0F);
        addShafts(root, -15.0F, -37.0F);
        addWheels(root, "front_", 6.0F, -13.0F, 56, 39);
        addWheels(root, "", 6.0F, 13.0F, 56, 39);
        return LayerDefinition.create(mesh, 128, 256);
    }

    public static LayerDefinition plow() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeListBuilder body = CubeListBuilder.create()
                .texOffs(16, 16).addBox(-8.0F, -11.0F, -7.0F, 16.0F, 2.0F, 16.0F)
                .texOffs(18, 34).addBox(-10.0F, -18.0F, -9.0F, 2.0F, 9.0F, 18.0F)
                .texOffs(18, 34).mirror().addBox(8.0F, -18.0F, -9.0F, 2.0F, 9.0F, 18.0F).mirror(false)
                .texOffs(0, 34).addBox(-8.0F, -18.0F, -9.0F, 16.0F, 9.0F, 2.0F);
        addBody(root, body, -9.0F, 0.0F);
        root.getChild("body").addOrReplaceChild("tines", CubeListBuilder.create()
                        .texOffs(18, 0).addBox(-10.0F, 0.0F, 0.0F, 20.0F, 9.0F, 0.0F, Set.of(Direction.NORTH)),
                PartPose.offsetAndRotation(0.0F, -9.0F, 9.0F, 22.5F * Mth.DEG_TO_RAD, 0.0F, 0.0F));
        addShafts(root, -16.0F, -28.0F);
        addWheels(root, "", 7.0F, 0.0F, 0, 79);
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

    private static void addShafts(PartDefinition root, float top, float tip) {
        root.addOrReplaceChild("shafts", CubeListBuilder.create()
                        .texOffs(64, 0).addBox(-7.0F, top, tip, 2.0F, 4.0F, 19.0F)
                        .texOffs(64, 0).mirror().addBox(5.0F, top, tip, 2.0F, 4.0F, 19.0F).mirror(false),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        root.addOrReplaceChild("harness", CubeListBuilder.create()
                        .texOffs(108, 0).addBox(-8.0F, -24.0F, tip, 1.0F, 11.0F, 3.0F)
                        .texOffs(108, 0).addBox(7.0F, -24.0F, tip, 1.0F, 11.0F, 3.0F)
                        .texOffs(90, 50).addBox(-8.0F, -25.0F, tip, 16.0F, 1.0F, 3.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void addWheels(PartDefinition root, String prefix, float radius, float z, int axleU, int axleV) {
        float y = 24.0F - radius;
        root.addOrReplaceChild(prefix + "axle", CubeListBuilder.create()
                .texOffs(axleU, axleV).addBox(-16.0F, -2.0F, -2.0F, 32.0F, 4.0F, 4.0F), PartPose.offset(0.0F, y, z));
        addWheel(root, prefix + "wheel_left", radius, 13.0F, y, z, false);
        addWheel(root, prefix + "wheel_right", radius, -13.0F, y, z, true);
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
