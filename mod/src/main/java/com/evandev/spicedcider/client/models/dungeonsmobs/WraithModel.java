package com.evandev.spicedcider.client.models.dungeonsmobs;

import com.evandev.spicedcider.entities.dungeonsmobs.Wraith;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class WraithModel extends HierarchicalModel<Wraith> {
    private final ModelPart root;
    private final ModelPart head;
    private final Map<String, ModelPart> parts;

    public WraithModel(ModelPart root) {
        this.root = root;
        ModelPart wraithRoot = root.getChild("root");
        ModelPart body = wraithRoot.getChild("body");
        ModelPart arms = body.getChild("arms");
        this.head = body.getChild("head");
        this.parts = Map.of(
                "root", wraithRoot,
                "body", body,
                "left_arm", arms.getChild("left_arm"),
                "right_arm", arms.getChild("right_arm"),
                "head", this.head);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 22.0F, 0.0F));

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(34, 49).addBox(-3.0F, 0.0F, -4.0F, 6.0F, 5.0F, 4.0F)
                        .texOffs(57, 43).addBox(-0.5F, -4.0F, 0.05F, 1.0F, 20.0F, 1.0F)
                        .texOffs(20, 20).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 24.0F, 4.0F, new CubeDeformation(-0.01F)),
                PartPose.offset(0.0F, -22.0F, 0.0F));

        PartDefinition arms = body.addOrReplaceChild("arms", CubeListBuilder.create(), PartPose.offset(0.0F, 2.0F, 0.0F));
        arms.addOrReplaceChild("left_arm", CubeListBuilder.create()
                        .texOffs(48, 20).addBox(-1.0F, -1.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                        .texOffs(57, 43).addBox(0.0F, 0.0F, -0.5F, 1.0F, 13.0F, 1.0F),
                PartPose.offset(5.0F, -1.0F, 0.0F));
        arms.addOrReplaceChild("right_arm", CubeListBuilder.create()
                        .texOffs(0, 20).addBox(-3.0F, -1.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                        .texOffs(57, 43).addBox(-1.0F, 0.0F, -0.5F, 1.0F, 13.0F, 1.0F),
                PartPose.offset(-5.0F, -1.0F, 0.0F));

        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0F, -8.0F, -3.5F, 6.0F, 4.0F, 6.0F)
                        .texOffs(0, 10).addBox(-2.0F, -4.0F, -3.5F, 4.0F, 3.0F, 1.0F)
                        .texOffs(0, 44).addBox(-4.0F, -9.0F, -4.5F, 8.0F, 12.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.5F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public @NotNull ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(@NotNull Wraith entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        float partial = ageInTicks - entity.tickCount;
        float life = ageInTicks / 20.0F;

        if (entity.fireballAnimationTick > 0) {
            float time = (Wraith.FIREBALL_LENGTH - entity.fireballAnimationTick + partial) / 20.0F;
            WraithAnimations.ATTACK.apply(this.parts, time, life, 1.0F);
        } else if (entity.teleportAnimationTick > 10) {
            float time = (Wraith.TELEPORT_LENGTH - entity.teleportAnimationTick + partial) / 20.0F;
            WraithAnimations.TELEPORT.apply(this.parts, time, life, 1.0F);
        } else {
            float fly = Mth.clamp((Math.abs(limbSwingAmount) - 0.1F) / 0.1F, 0.0F, 1.0F);
            if (fly < 1.0F) {
                WraithAnimations.IDLE.apply(this.parts, life, life, 1.0F - fly);
            }
            if (fly > 0.0F) {
                WraithAnimations.FLY.apply(this.parts, life, life, fly);
            }
        }

        this.head.xRot += headPitch * Mth.DEG_TO_RAD;
        this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD;
    }
}
