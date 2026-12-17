package com.evandev.spicedcider.client.models.lumberjackdwarf;

import com.evandev.spicedcider.client.renderer.lumberjackdwarf.LogSprites;
import com.evandev.spicedcider.client.renderer.lumberjackdwarf.LumberjackDwarfRenderTypes;
import com.evandev.spicedcider.entities.lumberjackdwarf.LumberjackDwarf;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;
import java.util.Map;

public class LumberjackDwarfModel extends EntityModel<LumberjackDwarf> {
    private static final float LEAN = 0.35F;
    private static final float REST_ARM = -0.35F;
    private static final int EYE_SHADE = 0xFF1C1C1C;
    private static final int EYE_GLOW = 0xFFB4F03C;
    private static final float[] CHOP_TIMES = {0.0F, 0.4F, 0.56F, 0.75F, 1.0F};
    private static final float[] CHOP_ARM = {REST_ARM, -3.0F, -0.7F, -0.7F, REST_ARM};
    private static final float[] CHOP_LEAN = {0.0F, -0.2F, 0.3F, 0.3F, 0.0F};

    private final ModelPart leftLeg = bone(2.5F, 13.0F, 1.0F, Map.of());
    private final ModelPart rightLeg = bone(-2.5F, 13.0F, 1.0F, Map.of());
    private final ModelPart leftVine = bone(-2.0F, 1.0F, -4.0F, Map.of());
    private final ModelPart rightVine = bone(1.0F, 1.0F, -4.0F, Map.of());
    private final ModelPart head = bone(0.0F, -11.0F, -3.0F, Map.of("left_vine", leftVine, "right_vine", rightVine));
    private final ModelPart leftArm = bone(6.5F, -11.0F, -1.5F, Map.of());
    private final ModelPart rightArm = bone(-6.5F, -11.0F, -1.5F, Map.of());
    private final ModelPart body = bone(0.0F, 13.0F, 0.0F, Map.of("head", head, "left_arm", leftArm, "right_arm", rightArm));

    private static final Box[] LEG = {
            new Box(-1.5F, 0.0F, -1.5F, 3, 11, 3, Skin.BARK, 5, 2),
            new Box(-3.5F, 5.0F, 0.0F, 7, 6, 0, Skin.ROOTS, 4, 4),
            new Box(0.0F, 5.0F, -3.5F, 0, 6, 7, Skin.ROOTS, 5, 4)
    };
    private static final Box[] BODY = {
            new Box(-5.0F, -14.0F, -4.0F, 10, 14, 8, Skin.UPRIGHT_LOG, 3, 1),
            new Box(-2.0F, -12.0F, 4.0F, 3, 3, 3, Skin.LYING_LOG, 6, 6),
            new Box(-0.5F, -18.0F, 4.0F, 0, 6, 6, Skin.TWIGS, 8, 2),
            new Box(-3.5F, -18.0F, 5.5F, 6, 6, 0, Skin.TWIGS, 2, 2)
    };
    private static final Box[] HEAD = {
            new Box(-4.0F, -8.0F, -4.0F, 8, 9, 5, Skin.UPRIGHT_LOG, 4, 3),
            new Box(-4.0F, -8.0F, -5.0F, 8, 3, 1, Skin.BARK, 4, 3),
            new Box(-4.0F, -5.0F, -5.0F, 1, 1, 1, Skin.BARK, 4, 6),
            new Box(-1.0F, -5.0F, -5.0F, 2, 1, 1, Skin.BARK, 7, 6),
            new Box(3.0F, -5.0F, -5.0F, 1, 1, 1, Skin.BARK, 11, 6),
            new Box(-4.0F, -4.0F, -5.0F, 8, 5, 1, Skin.BARK, 4, 7),
            new Box(-4.0F, -11.0F, -5.0F, 2, 3, 3, Skin.BARK, 1, 2),
            new Box(-1.0F, -10.0F, -5.0F, 2, 2, 3, Skin.BARK, 7, 5),
            new Box(2.0F, -12.0F, -5.0F, 2, 4, 3, Skin.BARK, 11, 1),
            new Box(-4.0F, -10.0F, -2.0F, 3, 2, 3, Skin.BARK, 4, 9),
            new Box(1.0F, -9.0F, -2.0F, 3, 1, 3, Skin.BARK, 9, 11),
            new Box(-6.0F, -16.0F, -3.0F, 12, 8, 0, Skin.TWIGS, 2, 0),
            new Box(0.0F, -16.0F, -8.0F, 0, 8, 12, Skin.TWIGS, 2, 0),
            new Box(1.0F, -11.0F, -2.0F, 3, 3, 3, Skin.LEAVES, 4, 4)
    };
    private static final Box[] EYES = {
            new Box(-3.0F, -5.0F, -5.0F, 2, 1, 1, Skin.EYE, 4, 4),
            new Box(1.0F, -5.0F, -5.0F, 2, 1, 1, Skin.EYE, 4, 4)
    };
    private static final Box[] ARM = {
            new Box(-1.5F, -1.0F, -1.5F, 3, 13, 3, Skin.UPRIGHT_LOG, 6, 1),
            new Box(-2.5F, 10.0F, 0.0F, 5, 5, 0, Skin.ROOTS, 5, 5),
            new Box(0.0F, 10.0F, -2.5F, 0, 5, 5, Skin.ROOTS, 6, 5)
    };
    private static final Box[] LONG_VINE = {new Box(-1.0F, 0.0F, 0.0F, 2, 7, 0, Skin.VINE, 3, 0)};
    private static final Box[] SHORT_VINE = {new Box(-1.0F, 0.0F, 0.0F, 2, 5, 0, Skin.VINE, 10, 2)};

    private final List<Piece> pieces = List.of(
            new Piece(LEG, leftLeg),
            new Piece(LEG, rightLeg),
            new Piece(BODY, body),
            new Piece(HEAD, body, head),
            new Piece(EYES, body, head),
            new Piece(LONG_VINE, body, head, leftVine),
            new Piece(SHORT_VINE, body, head, rightVine),
            new Piece(ARM, body, leftArm),
            new Piece(ARM, body, rightArm)
    );

    private LogSprites sprites;
    private int leafColor = -1;
    private int vineColor = -1;

    public LumberjackDwarfModel() {
        super(location -> LumberjackDwarfRenderTypes.BODY);
    }

    private static ModelPart bone(float x, float y, float z, Map<String, ModelPart> children) {
        ModelPart part = new ModelPart(List.of(), children);
        part.setInitialPose(PartPose.offset(x, y, z));
        part.resetPose();
        return part;
    }

    @Override
    public void setupAnim(LumberjackDwarf dwarf, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        body.getAllParts().forEach(ModelPart::resetPose);
        leftLeg.resetPose();
        rightLeg.resetPose();
        sprites = LogSprites.of(dwarf.getLog());
        leafColor = sprites.leafColor(dwarf.level(), dwarf.blockPosition());
        vineColor = sprites.vineColor(dwarf.level(), dwarf.blockPosition());

        float walk = Mth.triangleWave(limbSwing, 13.0F);
        rightLeg.xRot = -1.5F * walk * limbSwingAmount;
        leftLeg.xRot = 1.5F * walk * limbSwingAmount;

        float chop = dwarf.chopProgress(ageInTicks - dwarf.tickCount);
        body.xRot = LEAN + (chop > 0.0F ? keyframe(CHOP_LEAN, chop) : 0.0F);

        float rightSwing = (-0.2F + 1.5F * walk) * limbSwingAmount;
        rightArm.xRot = -body.xRot + rightSwing;
        leftArm.xRot = -body.xRot + (-0.2F - 1.5F * walk) * limbSwingAmount;
        if (chop > 0.0F) {
            rightArm.xRot = -body.xRot + keyframe(CHOP_ARM, chop);
        } else if (dwarf.hasAxe()) {
            rightArm.xRot = -body.xRot + REST_ARM + rightSwing * 0.3F;
        }
        AnimationUtils.bobArms(rightArm, leftArm, ageInTicks);

        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        head.xRot = -body.xRot + headPitch * Mth.DEG_TO_RAD;
        leftVine.xRot = -(body.xRot + head.xRot);
        rightVine.xRot = leftVine.xRot;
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
        for (Piece piece : pieces) {
            poseStack.pushPose();
            piece.transform(poseStack);
            PoseStack.Pose pose = poseStack.last();
            for (Box box : piece.boxes) {
                int tint = switch (box.skin) {
                    case LEAVES -> leafColor;
                    case VINE -> vineColor;
                    case ROOTS -> sprites.rootTint();
                    case EYE -> EYE_SHADE;
                    default -> -1;
                };
                if (box.skin != Skin.LEAVES || sprites.leaves() != null) {
                    box.draw(pose, buffer, packedLight, packedOverlay, tint == -1 ? color : FastColor.ARGB32.multiply(color, tint), sprites);
                }
            }
            poseStack.popPose();
        }
    }

    public void renderEyes(PoseStack poseStack, VertexConsumer buffer) {
        poseStack.pushPose();
        body.translateAndRotate(poseStack);
        head.translateAndRotate(poseStack);
        for (Box eye : EYES) {
            eye.glow(poseStack.last(), buffer);
        }
        poseStack.popPose();
    }

    private enum Skin {
        BARK, UPRIGHT_LOG, LYING_LOG, LEAVES, VINE, TWIGS, ROOTS, EYE;

        boolean plane() {
            return this == VINE || this == TWIGS || this == ROOTS;
        }
    }

    private record Piece(Box[] boxes, ModelPart... chain) {

        void transform(PoseStack poseStack) {
            for (ModelPart part : chain) {
                part.translateAndRotate(poseStack);
            }
        }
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
            if (skin.plane()) {
                drawPlane(pose, buffer, light, overlay, color, switch (skin) {
                    case VINE -> sprites.vine();
                    case TWIGS -> sprites.twigs();
                    default -> sprites.roots();
                });
                return;
            }
            for (Face face : Face.values()) {
                Quad quad = quad(pose, buffer, light, overlay, color, face);
                float faceWidth = quad.across.length();
                float faceHeight = quad.down.length();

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

        void glow(PoseStack.Pose pose, VertexConsumer buffer) {
            quad(pose, buffer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, EYE_GLOW, Face.FRONT)
                    .emit(null, 0, 1, 0, 1, 0, 16, 0, 16, false);
        }

        private Quad quad(PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay, int color, Face face) {
            Vector3f origin = corner(face.bx, face.by, face.bz);
            Vector3f across = corner(face.ax, face.ay, face.az).sub(origin);
            Vector3f down = corner(face.cx, face.cy, face.cz).sub(origin);
            Vector3f normal = pose.transformNormal(new Vector3f(down).cross(across).normalize(), new Vector3f());
            return new Quad(pose, buffer, light, overlay, color, origin, across, down, normal);
        }

        private void drawPlane(PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay, int color, TextureAtlasSprite sprite) {
            boolean facingSide = width == 0;
            int size = facingSide ? depth : width;
            Vector3f down = new Vector3f(0, height, 0);
            for (int side = 0; side < 2; side++) {
                Vector3f origin = facingSide ? corner(0, 0, side) : corner(side, 0, 0);
                int length = side == 0 ? size : -size;
                Vector3f across = facingSide ? new Vector3f(0, 0, length) : new Vector3f(length, 0, 0);
                Vector3f normal = pose.transformNormal(new Vector3f(down).cross(across).normalize(), new Vector3f());
                float u0 = side == 0 ? offsetU : offsetU + size;
                new Quad(pose, buffer, light, overlay, color, origin, across, down, normal)
                        .emit(sprite, 0, 1, 0, 1, u0, side == 0 ? offsetU + size : offsetU, offsetV, offsetV + height, false);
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

        void emit(@Nullable TextureAtlasSprite sprite, float fromAcross, float toAcross, float fromDown, float toDown, float u0, float u1, float v0, float v1, boolean sideways) {
            vertex(sprite, toAcross, fromDown, sideways ? u0 : u1, sideways ? v1 : v0);
            vertex(sprite, fromAcross, fromDown, u0, v0);
            vertex(sprite, fromAcross, toDown, sideways ? u1 : u0, sideways ? v0 : v1);
            vertex(sprite, toAcross, toDown, u1, v1);
        }

        private void vertex(@Nullable TextureAtlasSprite sprite, float alongAcross, float alongDown, float u, float v) {
            float px = (origin.x + across.x * alongAcross + down.x * alongDown) / 16.0F;
            float py = (origin.y + across.y * alongAcross + down.y * alongDown) / 16.0F;
            float pz = (origin.z + across.z * alongAcross + down.z * alongDown) / 16.0F;
            float spriteU = sprite == null ? u / 16.0F : sprite.getU(u / 16.0F);
            float spriteV = sprite == null ? v / 16.0F : sprite.getV(v / 16.0F);
            buffer.addVertex(pose, px, py, pz).setColor(color).setUv(spriteU, spriteV)
                    .setOverlay(overlay).setLight(light).setNormal(normal.x, normal.y, normal.z);
        }
    }
}
