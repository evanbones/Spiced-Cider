package com.evandev.spicedcider.client.models.dungeonsmobs;

import com.evandev.spicedcider.entities.dungeonsmobs.Wildfire;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class WildfireModel extends HierarchicalModel<Wildfire> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart[] shields = new ModelPart[Wildfire.MAX_SHIELDS];
    private final Map<String, ModelPart> parts;

    public WildfireModel(ModelPart root) {
        this.root = root;
        ModelPart everything = root.getChild("everything");
        ModelPart shieldRing = everything.getChild("shields");
        this.head = everything.getChild("head");
        for (int i = 0; i < this.shields.length; i++) {
            this.shields[i] = shieldRing.getChild("shield" + (i + 1));
        }
        this.parts = Map.of(
                "head", this.head,
                "rod", everything.getChild("rod"),
                "shields", shieldRing,
                "shield1", this.shields[0],
                "shield2", this.shields[1],
                "shield3", this.shields[2],
                "shield4", this.shields[3]);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition everything = mesh.getRoot().addOrReplaceChild("everything", CubeListBuilder.create(), PartPose.offset(0.0F, 9.0F, 0.0F));

        everything.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, -7.0F, 0.0F));
        everything.addOrReplaceChild("rod", CubeListBuilder.create().texOffs(2, 40).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 20.0F, 4.0F),
                PartPose.offset(0.0F, -6.0F, 0.0F));

        PartDefinition shields = everything.addOrReplaceChild("shields", CubeListBuilder.create(), PartPose.offset(0.0F, 14.0F, 0.0F));
        CubeListBuilder shield = CubeListBuilder.create().texOffs(20, 16).addBox(-5.0F, -8.0F, -1.0F, 10.0F, 17.0F, 2.0F);
        shields.addOrReplaceChild("shield1", shield, PartPose.offsetAndRotation(0.0F, -13.0F, -13.0F, -17.5F * Mth.DEG_TO_RAD, 0.0F, 0.0F));
        shields.addOrReplaceChild("shield2", shield, PartPose.offsetAndRotation(-13.0F, -13.0F, 0.0F, 0.0F, 90.0F * Mth.DEG_TO_RAD, 17.5F * Mth.DEG_TO_RAD));
        shields.addOrReplaceChild("shield3", shield, PartPose.offsetAndRotation(0.0F, -13.0F, 13.0F, 162.5F * Mth.DEG_TO_RAD, 0.0F, 180.0F * Mth.DEG_TO_RAD));
        shields.addOrReplaceChild("shield4", shield, PartPose.offsetAndRotation(13.0F, -13.0F, 0.0F, 0.0F, -90.0F * Mth.DEG_TO_RAD, -17.5F * Mth.DEG_TO_RAD));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public @NotNull ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(@NotNull Wildfire entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        float partial = ageInTicks - entity.tickCount;
        float life = ageInTicks / 20.0F;
        Vec3 velocity = entity.getDeltaMovement();
        WildfireAnimations.groundSpeed = (float) Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z) * 30.0F;

        if (entity.shockwaveAnimationTick > 0) {
            WildfireAnimations.SHOCKWAVE.apply(this.parts, (Wildfire.SHOCKWAVE_LENGTH - entity.shockwaveAnimationTick + partial) / 20.0F, life, 1.0F);
        } else if (entity.summonAnimationTick > 0) {
            WildfireAnimations.SUMMON.apply(this.parts, (Wildfire.SUMMON_LENGTH - entity.summonAnimationTick + partial) / 20.0F, life, 1.0F);
        } else if (entity.shootAnimationTick > 0) {
            WildfireAnimations.SHOOT.apply(this.parts, (Wildfire.SHOOT_LENGTH - entity.shootAnimationTick + partial) / 20.0F, life, 1.0F);
        } else {
            WildfireAnimations.IDLE.apply(this.parts, life, life, 1.0F);
        }

        int shieldCount = entity.getShields();
        for (int i = 0; i < this.shields.length; i++) {
            this.shields[i].visible = i >= this.shields.length - shieldCount;
        }

        this.head.xRot += headPitch * Mth.DEG_TO_RAD;
        this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD;
    }
}
