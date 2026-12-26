package com.evandev.spicedcider.client.models.armor;

import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.LivingEntity;

public class BronzeArmorModel extends HumanoidModel<LivingEntity> {
    private HumanoidModel<?> plain;

    public BronzeArmorModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = HumanoidArmorModel.createBodyLayer(new CubeDeformation(1.0F));
        PartDefinition root = mesh.getRoot();
        root.getChild("head")
                .addOrReplaceChild("crest", CubeListBuilder.create()
                        .texOffs(0, 32).addBox(-1.0F, -13.0F, -4.0F, 2.0F, 4.0F, 9.0F), PartPose.ZERO);
        root.getChild("right_arm")
                .addOrReplaceChild("pauldron", CubeListBuilder.create()
                        .texOffs(28, 32).addBox(-4.0F, -3.0F, -3.0F, 5.0F, 4.0F, 6.0F, new CubeDeformation(0.75F)), PartPose.ZERO);
        root.getChild("left_arm")
                .addOrReplaceChild("pauldron", CubeListBuilder.create()
                        .texOffs(28, 32).mirror().addBox(-1.0F, -3.0F, -3.0F, 5.0F, 4.0F, 6.0F, new CubeDeformation(0.75F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    public BronzeArmorModel over(HumanoidModel<?> original) {
        this.plain = original;
        return this;
    }

    public HumanoidModel<?> plain() {
        return this.plain;
    }
}
