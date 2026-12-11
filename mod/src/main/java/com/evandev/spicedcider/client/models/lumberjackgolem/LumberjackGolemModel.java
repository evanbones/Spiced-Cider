package com.evandev.spicedcider.client.models.lumberjackgolem;

import com.evandev.spicedcider.client.renderer.lumberjackgolem.LogSprites;
import com.evandev.spicedcider.entities.lumberjackgolem.LumberjackGolem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

import java.util.List;
import java.util.Map;

public class LumberjackGolemModel extends EntityModel<LumberjackGolem> {
    private static final float REST_ARM = -0.35F;
    private static final int EYE_SHADE = 0xFF2E2E2E;
    private static final float[] CHOP_TIMES = {0.0F, 0.4F, 0.56F, 0.75F, 1.0F};
    private static final float[] CHOP_ARM = {REST_ARM, -2.9F, -0.75F, -0.75F, REST_ARM};
    private static final float[] CHOP_LEAN = {0.0F, -0.12F, 0.22F, 0.22F, 0.0F};

    private final ModelPart leftLeg = bone(3.0F, 19.0F, 0.0F, Map.of());
    private final ModelPart rightLeg = bone(-3.0F, 19.0F, 0.0F, Map.of());
    private final ModelPart head = bone(0.0F, -12.0F, 0.0F, Map.of());
    private final ModelPart leftArm = bone(8.0F, -10.0F, 0.0F, Map.of());
    private final ModelPart rightArm = bone(-8.0F, -10.0F, 0.0F, Map.of());
    private final ModelPart body = bone(0.0F, 19.0F, 0.0F, Map.of("head", head, "left_arm", leftArm, "right_arm", rightArm));

    private static final Box[] LEG = {new Box(-1.5F, 0.0F, -1.5F, 3, 5, 3, Skin.BARK, 5, 9)};
    private static final Box[] BODY = {new Box(-6.0F, -12.0F, -5.0F, 12, 12, 10, Skin.LYING_LOG, 0, 0)};
    private static final Box[] HEAD = {
            new Box(-3.0F, -7.0F, -3.0F, 6, 7, 6, Skin.UPRIGHT_LOG, 2, 1),
            new Box(3.0F, -5.0F, -0.5F, 2, 1, 1, Skin.BARK, 7, 3),
            new Box(4.0F, -8.0F, -1.5F, 3, 3, 3, Skin.LEAVES, 4, 4),
            new Box(-2.0F, -5.0F, -3.02F, 1, 2, 1, Skin.EYE, 4, 4),
            new Box(1.0F, -5.0F, -3.02F, 1, 2, 1, Skin.EYE, 4, 4)
    };
    private static final Box[] LEFT_ARM = {
            new Box(-2.0F, -2.0F, -2.0F, 4, 10, 4, Skin.UPRIGHT_LOG, 9, 4),
            new Box(2.0F, 0.0F, -0.5F, 2, 1, 1, Skin.BARK, 3, 11),
            new Box(3.0F, -3.0F, -1.5F, 3, 3, 3, Skin.LEAVES, 9, 2)
    };
    private static final Box[] RIGHT_ARM = {
            new Box(-2.0F, -2.0F, -2.0F, 4, 10, 4, Skin.UPRIGHT_LOG, 1, 6),
            new Box(-4.0F, 1.0F, -0.5F, 2, 1, 1, Skin.BARK, 10, 6),
            new Box(-6.0F, -2.0F, -1.5F, 3, 3, 3, Skin.LEAVES, 1, 10)
    };

    private LogSprites sprites;
    private int leafColor = -1;

    public LumberjackGolemModel() {
        super(RenderType::entityCutout);
    }

    private static ModelPart bone(float x, float y, float z, Map<String, ModelPart> children) {
        ModelPart part = new ModelPart(List.of(), children);
        part.setInitialPose(PartPose.offset(x, y, z));
        part.resetPose();
        return part;
    }

    @Override
    public void setupAnim(LumberjackGolem golem, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        body.getAllParts().forEach(ModelPart::resetPose);
        leftLeg.resetPose();
        rightLeg.resetPose();
        sprites = LogSprites.of(golem.getLog());
        leafColor = sprites.leafColor(golem.level(), golem.blockPosition());

        float stride = Math.min(1.0F, limbSwingAmount * 3.0F);
        float step = Mth.cos(limbSwing * 1.3F) * 0.9F * stride;
        leftLeg.xRot = step;
        rightLeg.xRot = -step;
        leftArm.xRot = -step * 0.5F;
        rightArm.xRot = step * 0.5F;
        body.zRot = Mth.sin(limbSwing * 1.3F) * 0.05F * stride;
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.6F;
        head.xRot = headPitch * Mth.DEG_TO_RAD * 0.4F;
        float breath = Mth.sin(ageInTicks * 0.07F) * 0.03F;
        leftArm.zRot = -0.05F - breath;
        rightArm.zRot = 0.05F + breath;

        if (golem.hasAxe()) {
            rightArm.xRot = rightArm.xRot * 0.3F + REST_ARM;
        }
        float chop = golem.chopProgress(ageInTicks - golem.tickCount);
        if (chop > 0.0F) {
            rightArm.xRot = keyframe(CHOP_ARM, chop);
            body.xRot = keyframe(CHOP_LEAN, chop);
            head.xRot -= body.xRot * 0.5F;
        }
    }

    private static float keyframe(float[] values, float time) {
        for (int i = 1; i < CHOP_TIMES.length; i++) {
            if (time <= CHOP_TIMES[i]) {
                float progress = (time - CHOP_TIMES[i - 1]) / (CHOP_TIMES[i] - CHOP_TIMES[i - 1]);
                float eased = progress * progress * (3.0F - 2.0F * progress);
                return Mth.lerp(eased, values[i - 1], values[i]);
            }
        }
        return values[values.length - 1];
    }

    public void translateToHand(PoseStack poseStack) {
        body.translateAndRotate(poseStack);
        rightArm.translateAndRotate(poseStack);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        if (sprites == null) {
            return;
        }
        draw(poseStack, buffer, packedLight, packedOverlay, color, LEG, leftLeg);
        draw(poseStack, buffer, packedLight, packedOverlay, color, LEG, rightLeg);
        draw(poseStack, buffer, packedLight, packedOverlay, color, BODY, body);
        draw(poseStack, buffer, packedLight, packedOverlay, color, HEAD, body, head);
        draw(poseStack, buffer, packedLight, packedOverlay, color, LEFT_ARM, body, leftArm);
        draw(poseStack, buffer, packedLight, packedOverlay, color, RIGHT_ARM, body, rightArm);
    }

    private void draw(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color, Box[] boxes, ModelPart... chain) {
        poseStack.pushPose();
        for (ModelPart part : chain) {
            part.translateAndRotate(poseStack);
        }
        PoseStack.Pose pose = poseStack.last();
        for (Box box : boxes) {
            if (box.skin == Skin.LEAVES) {
                if (sprites.leaves() != null) {
                    box.draw(pose, buffer, light, overlay, leafColor == -1 ? color : FastColor.ARGB32.multiply(color, leafColor), sprites);
                }
            } else if (box.skin == Skin.EYE) {
                box.draw(pose, buffer, light, overlay, FastColor.ARGB32.multiply(color, EYE_SHADE), sprites);
            } else {
                box.draw(pose, buffer, light, overlay, color, sprites);
            }
        }
        poseStack.popPose();
    }

    private enum Skin {
        BARK, UPRIGHT_LOG, LYING_LOG, LEAVES, EYE
    }

    private enum Face {
        TOP(1, 0, 1, 0, 0, 1, 0, 0, 0),
        BOTTOM(1, 1, 0, 0, 1, 0, 0, 1, 1),
        WEST(0, 0, 0, 0, 0, 1, 0, 1, 1),
        FRONT(1, 0, 0, 0, 0, 0, 0, 1, 0),
        EAST(1, 0, 1, 1, 0, 0, 1, 1, 0),
        BACK(0, 0, 1, 1, 0, 1, 1, 1, 1);

        private final int ax, ay, az, bx, by, bz, cx, cy, cz;

        Face(int ax, int ay, int az, int bx, int by, int bz, int cx, int cy, int cz) {
            this.ax = ax;
            this.ay = ay;
            this.az = az;
            this.bx = bx;
            this.by = by;
            this.bz = bz;
            this.cx = cx;
            this.cy = cy;
            this.cz = cz;
        }

        boolean cap() {
            return this == TOP || this == BOTTOM;
        }

        boolean end() {
            return this == FRONT || this == BACK;
        }
    }

    private record Box(float x, float y, float z, int width, int height, int depth, Skin skin, int offsetU, int offsetV) {

        void draw(PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay, int color, LogSprites sprites) {
            if (skin == Skin.LEAVES) {
                drawCross(pose, buffer, light, overlay, color, sprites.leaves());
                return;
            }
            for (Face face : Face.values()) {
                Vector3f origin = corner(face.bx, face.by, face.bz);
                Vector3f across = corner(face.ax, face.ay, face.az).sub(origin);
                Vector3f down = corner(face.cx, face.cy, face.cz).sub(origin);
                Vector3f normal = pose.transformNormal(new Vector3f(down).cross(across).normalize(), new Vector3f());
                float faceWidth = across.length();
                float faceHeight = down.length();
                Quad quad = new Quad(pose, buffer, light, overlay, color, origin, across, down, normal);

                if (skin == Skin.EYE) {
                    quad.emit(sprites.side(), 0, 1, 0, 1, offsetU + 0.25F, offsetU + 0.75F, offsetV + 0.25F, offsetV + 0.75F, false);
                } else if (skin == Skin.UPRIGHT_LOG && face.cap() || skin == Skin.LYING_LOG && face.end()) {
                    float halfWidth = faceWidth / 2.0F;
                    float halfHeight = faceHeight / 2.0F;
                    for (int i = 0; i < 2; i++) {
                        for (int j = 0; j < 2; j++) {
                            float u = i == 0 ? 0.0F : 16.0F - halfWidth;
                            float v = j == 0 ? 0.0F : 16.0F - halfHeight;
                            quad.emit(sprites.end(), i * 0.5F, i * 0.5F + 0.5F, j * 0.5F, j * 0.5F + 0.5F, u, u + halfWidth, v, v + halfHeight, false);
                        }
                    }
                } else {
                    boolean sideways = skin == Skin.LYING_LOG && !face.cap();
                    float u = sideways ? offsetU + faceHeight : offsetU + faceWidth;
                    float v = sideways ? offsetV + faceWidth : offsetV + faceHeight;
                    quad.emit(sprites.side(), 0, 1, 0, 1, offsetU, u, offsetV, v, sideways);
                }
            }
        }

        private void drawCross(PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay, int color, TextureAtlasSprite sprite) {
            Vector3f down = new Vector3f(0, height, 0);
            for (int diagonal = 0; diagonal < 2; diagonal++) {
                Vector3f start = corner(diagonal, 0, 0);
                Vector3f end = corner(1 - diagonal, 0, 1);
                for (int side = 0; side < 2; side++) {
                    Vector3f origin = side == 0 ? start : end;
                    Vector3f across = new Vector3f(side == 0 ? end : start).sub(origin);
                    Vector3f normal = pose.transformNormal(new Vector3f(down).cross(across).normalize(), new Vector3f());
                    float faceWidth = across.length();
                    new Quad(pose, buffer, light, overlay, color, origin, across, down, normal)
                            .emit(sprite, 0, 1, 0, 1, offsetU, offsetU + faceWidth, offsetV, offsetV + height, false);
                }
            }
        }

        private Vector3f corner(int cornerX, int cornerY, int cornerZ) {
            return new Vector3f(x + cornerX * width, y + cornerY * height, z + cornerZ * depth);
        }
    }

    private record Quad(PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay, int color, Vector3f origin, Vector3f across, Vector3f down, Vector3f normal) {

        void emit(TextureAtlasSprite sprite, float fromAcross, float toAcross, float fromDown, float toDown, float u0, float u1, float v0, float v1, boolean sideways) {
            vertex(sprite, toAcross, fromDown, sideways ? u0 : u1, sideways ? v1 : v0);
            vertex(sprite, fromAcross, fromDown, u0, v0);
            vertex(sprite, fromAcross, toDown, sideways ? u1 : u0, sideways ? v0 : v1);
            vertex(sprite, toAcross, toDown, u1, v1);
        }

        private void vertex(TextureAtlasSprite sprite, float alongAcross, float alongDown, float u, float v) {
            float px = (origin.x + across.x * alongAcross + down.x * alongDown) / 16.0F;
            float py = (origin.y + across.y * alongAcross + down.y * alongDown) / 16.0F;
            float pz = (origin.z + across.z * alongAcross + down.z * alongDown) / 16.0F;
            buffer.addVertex(pose, px, py, pz).setColor(color).setUv(sprite.getU(u / 16.0F), sprite.getV(v / 16.0F))
                    .setOverlay(overlay).setLight(light).setNormal(normal.x, normal.y, normal.z);
        }
    }
}
