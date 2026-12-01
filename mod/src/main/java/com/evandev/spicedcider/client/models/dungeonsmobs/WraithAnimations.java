package com.evandev.spicedcider.client.models.dungeonsmobs;

import com.evandev.spicedcider.client.models.dungeonsmobs.BoneAnimation.Key;
import com.evandev.spicedcider.client.models.dungeonsmobs.BoneAnimation.Target;
import com.evandev.spicedcider.client.models.dungeonsmobs.BoneAnimation.Value;

import static com.evandev.spicedcider.client.models.dungeonsmobs.BoneAnimation.c;
import static com.evandev.spicedcider.client.models.dungeonsmobs.BoneAnimation.cos;
import static com.evandev.spicedcider.client.models.dungeonsmobs.BoneAnimation.key;
import static com.evandev.spicedcider.client.models.dungeonsmobs.BoneAnimation.linear;

public final class WraithAnimations {
    private static final String ROOT = "root";
    private static final String BODY = "body";
    private static final String LEFT_ARM = "left_arm";
    private static final String RIGHT_ARM = "right_arm";
    private static final String HEAD = "head";

    private static Value bodySwayX(float base) {
        return (a, l) -> base + cos(a * 150.0F) * 5.0F;
    }

    private static final Value BODY_SWAY_Y = (a, l) -> cos(a * 75.0F) * 2.0F;
    private static final Value BODY_SWAY_Z = (a, l) -> cos(a * 75.0F) * 1.5F;

    private static Value bodyBob(float base) {
        return (a, l) -> base + cos(a * 75.0F) * 0.5F;
    }

    private static Value armSway(float base) {
        return (a, l) -> base + cos(a * 150.0F + 100.0F) * 5.0F;
    }

    private static Value headSway(float base) {
        return (a, l) -> base + cos(a * 150.0F - 50.0F) * -6.0F;
    }

    private static Key idleBody(float time, boolean eased) {
        return new Key(time, eased, bodySwayX(27.5F), BODY_SWAY_Y, BODY_SWAY_Z);
    }

    private static Key idleLeftArm(float time, boolean eased) {
        return new Key(time, eased, armSway(-90.0039F), c(-4.96059F), c(0.35038F));
    }

    private static Key idleRightArm(float time, boolean eased) {
        return new Key(time, eased, armSway(-97.1738F), c(10.23537F), c(1.19959F));
    }

    private static Key idleHead(float time, boolean eased) {
        return new Key(time, eased, headSway(-22.5F), c(0.0F), c(0.0F));
    }

    public static final BoneAnimation IDLE = new BoneAnimation(0.0F)
            .constant(ROOT, Target.POSITION, c(0.0F), c(0.0F), c(-2.0F))
            .channel(BODY, Target.ROTATION, idleBody(0.0F, false))
            .constant(BODY, Target.POSITION, c(0.0F), bodyBob(0.0F), c(0.0F))
            .channel(LEFT_ARM, Target.ROTATION, idleLeftArm(0.0F, false))
            .channel(RIGHT_ARM, Target.ROTATION, idleRightArm(0.0F, false))
            .channel(HEAD, Target.ROTATION, idleHead(0.0F, false));

    public static final BoneAnimation FLY = new BoneAnimation(0.0F)
            .constant(ROOT, Target.POSITION, c(0.0F), c(-1.0F), c(-5.0F))
            .constant(BODY, Target.ROTATION, (a, l) -> 50.0F + cos(a * 500.0F) * 2.5F, c(0.0F), (a, l) -> cos(a * 250.0F) * 2.0F)
            .constant(BODY, Target.POSITION, c(0.0F), (a, l) -> -2.0F + cos(a * 500.0F - 50.0F) * 0.5F, c(-1.0F))
            .constant(LEFT_ARM, Target.ROTATION, (a, l) -> -100.3453F + cos(a * 500.0F + 50.0F) * 3.0F, c(-14.76689F), c(2.66399F))
            .constant(RIGHT_ARM, Target.ROTATION, (a, l) -> -100.3453F + cos(a * 500.0F + 50.0F) * 3.0F, c(14.7669F), c(-2.664F))
            .constant(HEAD, Target.ROTATION, (a, l) -> -47.5F + cos(a * 500.0F + 50.0F) * -1.5F, c(0.0F), c(0.0F));

    public static final BoneAnimation ATTACK = new BoneAnimation(2.0F)
            .constant(ROOT, Target.POSITION, c(0.0F), c(0.0F), c(-2.0F))
            .channel(BODY, Target.ROTATION,
                    new Key(0.0F, false, bodySwayX(27.5F), BODY_SWAY_Y, BODY_SWAY_Z),
                    key(0.125F, bodySwayX(32.5F), BODY_SWAY_Y, BODY_SWAY_Z),
                    key(0.5F, bodySwayX(-7.5F), BODY_SWAY_Y, BODY_SWAY_Z),
                    key(0.875F, bodySwayX(-10.0F), BODY_SWAY_Y, BODY_SWAY_Z),
                    key(1.125F, bodySwayX(70.0F), BODY_SWAY_Y, BODY_SWAY_Z),
                    key(1.25F, bodySwayX(70.0F), BODY_SWAY_Y, BODY_SWAY_Z),
                    key(1.75F, bodySwayX(17.5F), BODY_SWAY_Y, BODY_SWAY_Z),
                    key(2.0F, bodySwayX(27.5F), BODY_SWAY_Y, BODY_SWAY_Z))
            .channel(BODY, Target.POSITION,
                    linear(0.0F, c(0.0F), bodyBob(0.0F), c(0.0F)),
                    key(0.5F, c(0.0F), bodyBob(0.0F), c(5.0F)),
                    key(0.875F, c(0.0F), bodyBob(0.0F), c(5.0F)),
                    key(1.125F, c(0.0F), bodyBob(-4.0F), c(-4.0F)),
                    key(1.25F, c(0.0F), bodyBob(-4.0F), c(-4.0F)),
                    key(1.75F, c(0.0F), bodyBob(0.0F), c(0.0F)),
                    key(2.0F, c(0.0F), bodyBob(0.0F), c(0.0F)))
            .channel(LEFT_ARM, Target.ROTATION,
                    idleLeftArm(0.0F, false),
                    key(0.5F, armSway(-200.0039F), c(-4.96F), c(0.35F)),
                    key(0.75F, armSway(-200.0039F), c(-4.96F), c(0.35F)),
                    key(1.25F, armSway(-60.0039F), c(-4.96F), c(0.35F)),
                    key(1.625F, armSway(-117.5039F), c(-4.96059F), c(0.35038F)),
                    idleLeftArm(1.875F, true))
            .channel(RIGHT_ARM, Target.ROTATION,
                    idleRightArm(0.0F, false),
                    key(0.5F, armSway(-200.0039F), c(4.96F), c(-0.35F)),
                    key(0.75F, armSway(-200.0039F), c(4.96F), c(-0.35F)),
                    key(1.25F, armSway(-60.0039F), c(4.96F), c(-0.35F)),
                    key(1.625F, armSway(-117.5039F), c(10.2354F), c(-0.3504F)),
                    idleRightArm(1.875F, true))
            .channel(HEAD, Target.ROTATION,
                    idleHead(0.0F, false),
                    key(0.375F, headSway(7.5F), c(0.0F), c(0.0F)),
                    key(0.75F, headSway(-25.0F), c(0.0F), c(0.0F)),
                    key(1.0F, headSway(-37.5F), c(0.0F), c(0.0F)),
                    key(1.375F, headSway(7.5F), c(0.0F), c(0.0F)),
                    key(1.75F, headSway(-35.0F), c(0.0F), c(0.0F)),
                    idleHead(2.0F, true));

    public static final BoneAnimation TELEPORT = new BoneAnimation(2.0F)
            .channel(ROOT, Target.POSITION,
                    linear(0.0F, 0.0F, 0.0F, -2.0F),
                    key(0.5F, 0.0F, -2.0F, -2.0F),
                    key(1.125F, 0.0F, 2.5F, -2.0F),
                    key(1.75F, 0.0F, -1.0F, -2.0F),
                    key(2.0F, 0.0F, 0.0F, -2.0F))
            .channel(ROOT, Target.SCALE,
                    linear(1.0F, 1.0F, 1.0F, 1.0F),
                    key(1.0833F, 0.0F, 1.0F, 1.0F),
                    key(1.1667F, 0.0F, 1.0F, 1.0F),
                    linear(1.25F, 1.0F, 1.0F, 1.0F))
            .channel(BODY, Target.ROTATION,
                    idleBody(0.0F, false),
                    key(0.4167F, 37.5F, 0.0F, 0.0F),
                    key(0.7917F, 5.0F, 0.0F, 0.0F),
                    key(1.5833F, 42.5F, 0.0F, 0.0F),
                    idleBody(2.0F, true))
            .constant(BODY, Target.POSITION, c(0.0F), bodyBob(0.0F), c(0.0F))
            .channel(LEFT_ARM, Target.ROTATION,
                    idleLeftArm(0.0F, false),
                    key(0.375F, -70.0039F, -4.96F, 0.35F),
                    key(0.75F, -165.0F, -4.96F, 0.35F),
                    key(1.0F, -167.5F, -4.96F, 0.35F),
                    key(1.5F, -65.0F, -4.96F, 0.35F),
                    idleLeftArm(2.0F, true))
            .channel(RIGHT_ARM, Target.ROTATION,
                    idleRightArm(0.0F, false),
                    key(0.375F, -70.0039F, 4.96F, -0.35F),
                    key(0.75F, -165.0F, 4.96F, -0.35F),
                    key(1.0F, -167.5F, 4.96F, -0.35F),
                    key(1.5F, -65.0F, 4.96F, -0.35F),
                    idleRightArm(2.0F, true))
            .channel(HEAD, Target.ROTATION,
                    idleHead(0.0F, false),
                    key(0.5F, 5.0F, 0.0F, 0.0F),
                    key(1.125F, -45.0F, 0.0F, 0.0F),
                    key(1.625F, -12.5F, 0.0F, 0.0F),
                    idleHead(2.0F, true));
}
