package com.evandev.spicedcider.client.models.dungeonsmobs;

import com.evandev.spicedcider.client.models.dungeonsmobs.BoneAnimation.Target;
import com.evandev.spicedcider.client.models.dungeonsmobs.BoneAnimation.Value;
import net.minecraft.util.Mth;

import static com.evandev.spicedcider.client.models.dungeonsmobs.BoneAnimation.c;
import static com.evandev.spicedcider.client.models.dungeonsmobs.BoneAnimation.cos;
import static com.evandev.spicedcider.client.models.dungeonsmobs.BoneAnimation.key;
import static com.evandev.spicedcider.client.models.dungeonsmobs.BoneAnimation.linear;

public final class WildfireAnimations {
    private static final String ROD = "rod";
    private static final String HEAD = "head";
    private static final String SHIELDS = "shields";
    private static final String[] SHIELD = {"shield1", "shield2", "shield3", "shield4"};
    private static final float[] SHIELD_PHASE = {0.0F, 75.0F, 50.0F, 25.0F};
    private static final float[][] SHIELD_OUT = {{0.0F, -1.0F}, {-1.0F, 0.0F}, {0.0F, 1.0F}, {1.0F, 0.0F}};

    static float groundSpeed;

    private static final Value ZERO = c(0.0F);
    private static final Value ROD_TILT = (a, l) -> Mth.clamp(groundSpeed * 5.0F, -35.0F, 35.0F);
    private static final Value HEAD_LEAN = (a, l) -> Mth.clamp(-groundSpeed * 0.1F, -0.7F, 0.7F);
    private static final Value SPIN = (a, l) -> l * 150.0F;

    private static Value rodBob(float base) {
        return (a, l) -> base + cos(l * 150.0F + 100.0F) * 0.5F;
    }

    private static Value headBob(float base) {
        return (a, l) -> base + cos(l * 150.0F + 125.0F) * 0.5F;
    }

    private static final Value HEAD_IDLE_Y = (a, l) -> Mth.clamp(-groundSpeed * 0.1F, -0.7F, 0.7F) + cos(l * 150.0F + 125.0F) * 0.5F;

    private static Value shieldBob(float phase, float base) {
        return (a, l) -> base + cos(l * 150.0F + phase) * 0.75F;
    }

    private static BoneAnimation withShieldBob(BoneAnimation animation) {
        for (int i = 0; i < SHIELD.length; i++) {
            animation.constant(SHIELD[i], Target.POSITION, ZERO, shieldBob(SHIELD_PHASE[i], 0.0F), ZERO);
        }
        return animation;
    }

    public static final BoneAnimation IDLE = withShieldBob(new BoneAnimation(0.0F)
            .constant(ROD, Target.ROTATION, ROD_TILT, ZERO, ZERO)
            .constant(ROD, Target.POSITION, ZERO, rodBob(0.0F), ZERO)
            .constant(HEAD, Target.POSITION, ZERO, HEAD_IDLE_Y, HEAD_LEAN)
            .constant(SHIELDS, Target.ROTATION, ZERO, SPIN, ZERO));

    public static final BoneAnimation SHOOT = withShieldBob(new BoneAnimation(0.625F)
            .channel(ROD, Target.ROTATION,
                    linear(0.0F, 0.0F, 0.0F, 0.0F),
                    key(0.2083F, -7.5F, 0.0F, 0.0F),
                    key(0.375F, 10.0F, 0.0F, 0.0F),
                    key(0.5833F, 0.0F, 0.0F, 0.0F))
            .channel(ROD, Target.POSITION,
                    linear(0.0F, ZERO, rodBob(0.0F), ZERO),
                    key(0.2083F, ZERO, rodBob(0.0F), c(3.0F)),
                    key(0.375F, ZERO, rodBob(0.0F), c(-2.0F)),
                    key(0.5833F, ZERO, rodBob(0.0F), ZERO))
            .channel(HEAD, Target.ROTATION,
                    linear(0.0F, 0.0F, 0.0F, 0.0F),
                    key(0.25F, -15.0F, 0.0F, 0.0F),
                    key(0.4167F, 7.5F, 0.0F, 0.0F),
                    key(0.625F, 0.0F, 0.0F, 0.0F))
            .channel(HEAD, Target.POSITION,
                    linear(0.0F, ZERO, headBob(0.0F), ZERO),
                    key(0.2083F, ZERO, headBob(0.0F), c(3.0F)),
                    key(0.4167F, ZERO, headBob(-0.5F), c(-2.5F)),
                    key(0.625F, ZERO, headBob(0.0F), ZERO))
            .constant(SHIELDS, Target.ROTATION, ZERO, SPIN, ZERO)
            .channel(SHIELDS, Target.POSITION,
                    linear(0.0F, 0.0F, 0.0F, 0.0F),
                    key(0.25F, 0.0F, 0.0F, 1.5F),
                    key(0.4583F, 0.0F, 0.0F, -1.5F),
                    key(0.625F, 0.0F, 0.0F, 0.0F)));

    public static final BoneAnimation SUMMON = summon();

    private static BoneAnimation summon() {
        BoneAnimation animation = new BoneAnimation(2.125F)
                .channel(ROD, Target.ROTATION,
                        linear(0.0F, 0.0F, 0.0F, 0.0F),
                        linear(0.5417F, 0.0F, 0.0F, 0.0F),
                        key(1.1667F, 0.0F, -360.0F, 0.0F),
                        key(1.7917F, 0.0F, 0.0F, 0.0F))
                .constant(ROD, Target.POSITION, ZERO, rodBob(0.0F), ZERO)
                .channel(HEAD, Target.ROTATION,
                        linear(0.0F, 0.0F, 0.0F, 0.0F),
                        linear(0.75F, 0.0F, 0.0F, 0.0F),
                        key(1.375F, 0.0F, 360.0F, 0.0F),
                        key(2.0F, 0.0F, 0.0F, 0.0F))
                .constant(HEAD, Target.POSITION, ZERO, headBob(0.0F), ZERO)
                .channel(SHIELDS, Target.ROTATION,
                        linear(0.0F, ZERO, SPIN, ZERO),
                        key(1.0F, ZERO, (a, l) -> -l * 300.0F, ZERO),
                        key(2.0F, ZERO, SPIN, ZERO));
        for (int i = 0; i < SHIELD.length; i++) {
            float outX = SHIELD_OUT[i][0] * 3.0F;
            float outZ = SHIELD_OUT[i][1] * 3.0F;
            animation.channel(SHIELD[i], Target.POSITION,
                    linear(0.0F, ZERO, shieldBob(SHIELD_PHASE[i], 0.0F), ZERO),
                    linear(1.125F, 0.0F, -0.58F, 0.0F),
                    key(1.625F, c(outX), shieldBob(50.0F, 4.0F), c(outZ)),
                    key(2.125F, ZERO, shieldBob(50.0F, 0.0F), ZERO));
        }
        return animation;
    }

    public static final BoneAnimation SHOCKWAVE = shockwave();

    private static BoneAnimation shockwave() {
        BoneAnimation animation = new BoneAnimation(1.125F)
                .constant(ROD, Target.ROTATION, ROD_TILT, ZERO, ZERO)
                .channel(ROD, Target.POSITION,
                        linear(0.0F, ZERO, rodBob(0.0F), ZERO),
                        key(0.125F, 0.0F, -0.5F, 0.0F),
                        key(0.375F, 0.0F, 4.5F, 0.0F),
                        key(0.5417F, 0.0F, 4.5F, 0.0F),
                        key(0.6667F, 0.0F, -1.0F, 0.0F),
                        key(0.8333F, 0.0F, -1.0F, 0.0F),
                        key(1.0F, ZERO, rodBob(0.0F), ZERO))
                .channel(ROD, Target.SCALE,
                        linear(0.625F, 1.0F, 1.0F, 1.0F),
                        key(0.7083F, 1.05F, 1.05F, 1.05F),
                        key(0.7917F, 1.0F, 1.0F, 1.0F))
                .channel(HEAD, Target.ROTATION,
                        linear(0.0F, 0.0F, 0.0F, 0.0F),
                        key(0.25F, 0.0F, 0.0F, 0.0F),
                        key(0.5417F, 10.0F, 0.0F, 0.0F),
                        key(0.7083F, -2.5F, 0.0F, 0.0F),
                        key(0.875F, 0.0F, 0.0F, 0.0F))
                .channel(HEAD, Target.POSITION,
                        linear(0.0F, ZERO, HEAD_IDLE_Y, HEAD_LEAN),
                        key(0.2083F, 0.0F, -0.5F, 0.0F),
                        key(0.4583F, 0.0F, 4.5F, 0.0F),
                        key(0.625F, 0.0F, 4.5F, 0.0F),
                        key(0.75F, 0.0F, -2.5F, 0.0F),
                        key(0.9167F, 0.0F, -2.5F, 0.0F),
                        linear(1.125F, ZERO, HEAD_IDLE_Y, HEAD_LEAN))
                .channel(HEAD, Target.SCALE,
                        linear(0.7083F, 1.0F, 1.0F, 1.0F),
                        key(0.7917F, 1.05F, 1.05F, 1.05F),
                        key(0.875F, 1.0F, 1.0F, 1.0F))
                .constant(SHIELDS, Target.ROTATION, ZERO, SPIN, ZERO);
        for (int i = 0; i < SHIELD.length; i++) {
            float outX = SHIELD_OUT[i][0] * 5.0F;
            float outZ = SHIELD_OUT[i][1] * 5.0F;
            Value bob = shieldBob(25.0F, 0.0F);
            animation.channel(SHIELD[i], Target.POSITION,
                    linear(0.0F, ZERO, shieldBob(SHIELD_PHASE[i], 0.0F), ZERO),
                    linear(0.6667F, ZERO, bob, ZERO),
                    key(0.8333F, c(outX), bob, c(outZ)),
                    key(0.9583F, c(outX), bob, c(outZ)),
                    key(1.125F, ZERO, bob, ZERO));
        }
        return animation;
    }
}
