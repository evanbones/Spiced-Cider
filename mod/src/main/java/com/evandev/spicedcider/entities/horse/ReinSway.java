package com.evandev.spicedcider.entities.horse;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.HumanoidArm;

public class ReinSway {
    private static float left;
    private static float right;

    public static void hold(HumanoidArm arm, float sway) {
        if (arm == HumanoidArm.LEFT) left = sway;
        else right = sway;
    }

    public static void apply(PlayerModel<?> model) {
        if (left != 0.0F) {
            model.leftArm.xRot += left;
            model.leftSleeve.copyFrom(model.leftArm);
        }
        if (right != 0.0F) {
            model.rightArm.xRot += right;
            model.rightSleeve.copyFrom(model.rightArm);
        }
        left = 0.0F;
        right = 0.0F;
    }
}
