package com.evandev.spicedcider.entities.horse;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.entities.vehicle.VehicleHitch;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.phys.Vec3;

public class HorseGait {
    public static final int LEFT_HIND = 0;
    public static final int RIGHT_HIND = 1;
    public static final int LEFT_FRONT = 2;
    public static final int RIGHT_FRONT = 3;

    private static final float[] WALK_BEAT = {0.0F, 0.5F, 0.25F, 0.75F};
    private static final float[] TROT_BEAT = {0.0F, 0.5F, 0.5F, 0.0F};
    private static final float[] GALLOP_BEAT = {0.12F, 0.0F, 0.52F, 0.4F};
    private static final float BLOCKS_PER_SPEED = 2.1F;
    private static final float WALK_SPEED = 0.008F;
    private static final float TROT_SPEED = 0.13F;
    private static final float BLEND = 0.14F;
    private static final float MAX_CADENCE = 0.13F;
    private static final float WALK_STRIDE = 2.4F;
    private static final float TROT_CADENCE = 0.05F;
    private static final float TROT_CADENCE_GAIN = 0.07F;
    private static final float GALLOP_STRIDE = 5.0F;
    private static final float DEGREES_PER_STEP = 55.0F;
    private static final float TELEPORT_TURN = 45.0F;

    private float walk, walkO, trot, trotO, gallop, gallopO;
    private float lean, leanO, pivot, pivotO, air, airO;
    private float phase, phaseO, pivotPhase, pivotPhaseO;
    private float rise, riseO, tilt, tiltO;
    private float speed;
    private float yawRate;

    public static boolean isEnabled(AbstractHorse horse) {
        return HorseMotion.isHorse(horse) && SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.horseGaits, false);
    }

    public static HorseGait of(AbstractHorse horse) {
        return ((HorseMotionHolder) horse).spicedcider$gait();
    }

    public void tick(AbstractHorse horse) {
        walkO = walk;
        trotO = trot;
        gallopO = gallop;
        leanO = lean;
        pivotO = pivot;
        airO = air;
        riseO = rise;
        tiltO = tilt;
        phaseO = phase;
        pivotPhaseO = pivotPhase;

        float size = horse.isBaby() ? 0.55F : 1.0F;
        Vec3 moved = new Vec3(horse.getX() - horse.xo, 0.0, horse.getZ() - horse.zo);
        boolean backing = moved.dot(Vec3.directionFromRotation(0.0F, horse.yBodyRot)) < 0.0;
        speed += ((float) Math.min(moved.length(), 1.5) - speed) * 0.4F;
        float turned = Mth.wrapDegrees(horse.yBodyRot - horse.yBodyRotO);
        if (Math.abs(turned) > TELEPORT_TURN) turned = 0.0F;
        yawRate += (turned - yawRate) * 0.35F;

        float gallopSpeed = Math.max(0.2F, (float) horse.getAttributeValue(Attributes.MOVEMENT_SPEED) * BLOCKS_PER_SPEED * 0.75F) * size;
        boolean galloping = speed > gallopSpeed && !backing && !horse.isInWater();
        boolean trotting = !galloping && speed > TROT_SPEED * size && !backing;
        boolean walking = !galloping && !trotting && speed > WALK_SPEED;
        gallop = Mth.approach(gallop, galloping ? 1.0F : 0.0F, BLEND);
        trot = Mth.approach(trot, trotting ? 1.0F : 0.0F, BLEND);
        walk = Mth.approach(walk, walking ? 1.0F : 0.0F, BLEND);
        boolean airborne = !horse.onGround() && !horse.isInWater() && Math.abs(horse.getY() - horse.yo) > 0.05;
        air = Mth.approach(air, airborne ? 1.0F : 0.0F, 0.25F);
        float climb = airborne ? (float) (horse.getY() - horse.yo) : 0.0F;
        rise += (Mth.clamp(climb / 0.45F, -1.0F, 1.0F) - rise) * 0.4F;
        float slope = (float) Mth.atan2(climb, Math.max(speed, 0.3F)) * Mth.RAD_TO_DEG;
        tilt += (Mth.clamp(slope * 0.5F, -22.0F, 28.0F) - tilt) * 0.35F;

        float moving = Math.min(1.0F, walk + trot + gallop);
        if (moving > 0.0F) {
            float pace = speed / size;
            float strides = walk * pace / WALK_STRIDE + trot * (TROT_CADENCE + TROT_CADENCE_GAIN * pace) + gallop * pace / GALLOP_STRIDE;
            float cadence = Math.min(strides / (walk + trot + gallop), MAX_CADENCE) * (1.0F - air);
            phase += backing ? -cadence : cadence;
        }
        pivotPhase += Math.abs(turned) / DEGREES_PER_STEP;
        if (Math.abs(phase) > 64.0F) {
            int whole = (int) phase;
            phase -= whole;
            phaseO -= whole;
        }
        if (pivotPhase > 64.0F) {
            pivotPhase -= 64.0F;
            pivotPhaseO -= 64.0F;
        }

        float leanTarget = VehicleHitch.vehicleOf(horse) != null ? 0.0F : Mth.clamp(yawRate / 3.5F, -1.0F, 1.0F) * (0.5F * trot + gallop);
        lean = Mth.approach(lean, leanTarget, 0.12F);
        pivot = Mth.approach(pivot, Mth.clamp(yawRate / 2.5F, -1.0F, 1.0F) * (1.0F - moving), 0.2F);
    }

    private static float cycle(float phase) {
        return phase - Mth.floor(phase);
    }

    private static float sweep(float beat, float stance) {
        if (beat < stance) return -1.0F + 2.0F * beat / stance;
        float swing = (beat - stance) / (1.0F - stance);
        return 1.0F - 2.0F * swing * swing * (3.0F - 2.0F * swing);
    }

    private static float raise(float beat, float stance) {
        return beat < stance ? 0.0F : Mth.sin(Mth.PI * (beat - stance) / (1.0F - stance));
    }

    public Pose pose(float partialTick) {
        return new Pose(
                Mth.lerp(partialTick, walkO, walk), Mth.lerp(partialTick, trotO, trot), Mth.lerp(partialTick, gallopO, gallop),
                Mth.lerp(partialTick, leanO, lean), Mth.lerp(partialTick, pivotO, pivot), Mth.lerp(partialTick, airO, air),
                Mth.lerp(partialTick, phaseO, phase), Mth.lerp(partialTick, pivotPhaseO, pivotPhase),
                Mth.lerp(partialTick, riseO, rise), Mth.lerp(partialTick, tiltO, tilt));
    }

    public record Pose(float walk, float trot, float gallop, float lean, float pivot, float air, float phase, float pivotPhase,
                       float rise, float tilt) {

        private float wave(float cyclesPerStride, float offset) {
            return Mth.sin(Mth.TWO_PI * (phase * cyclesPerStride + offset));
        }

        private float grounded() {
            return 1.0F - air;
        }

        public float legSwing(int leg) {
            boolean front = leg >= LEFT_FRONT;
            float angle = walk * sweep(cycle(phase - WALK_BEAT[leg]), 0.62F) * (front ? 0.36F : 0.32F)
                    + trot * sweep(cycle(phase - TROT_BEAT[leg]), 0.46F) * (front ? 0.58F : 0.52F)
                    + gallop * sweep(cycle(phase - GALLOP_BEAT[leg]), 0.32F) * (front ? 0.95F : 0.85F);
            float climbing = 0.5F + 0.5F * rise;
            float leap = front ? Mth.lerp(climbing, -0.35F, -1.0F) : Mth.lerp(climbing, -0.25F, 0.85F);
            leap += leg == LEFT_FRONT || leg == LEFT_HIND ? -0.08F : 0.08F;
            return Mth.lerp(air, angle, leap);
        }

        public float legLift(int leg) {
            float lift = walk * raise(cycle(phase - WALK_BEAT[leg]), 0.62F)
                    + trot * raise(cycle(phase - TROT_BEAT[leg]), 0.46F) * 2.0F
                    + gallop * raise(cycle(phase - GALLOP_BEAT[leg]), 0.32F) * (leg >= LEFT_FRONT ? 2.6F : 2.0F);
            float step = Math.max(0.0F, Mth.cos(Mth.TWO_PI * (pivotPhase - TROT_BEAT[leg]))) * 1.6F * Math.abs(pivot);
            float tuck = air * (leg >= LEFT_FRONT ? 3.5F * Math.max(0.0F, rise) : 2.0F * Math.max(0.0F, -rise));
            return lift * grounded() + step + tuck;
        }

        public float legSpread(int leg) {
            return Mth.sin(Mth.TWO_PI * (pivotPhase - TROT_BEAT[leg])) * pivot * (leg >= LEFT_FRONT ? 0.2F : -0.12F);
        }

        public float bodyLift() {
            float bounce = walk * 0.15F * (1.0F + wave(2.0F, 0.0F))
                    + trot * 0.45F * (1.0F + wave(2.0F, 0.1F))
                    + gallop * 0.8F * (1.0F + wave(1.0F, 0.35F));
            return bounce * grounded();
        }

        public float bodyPitch() {
            return -gallop * 0.06F * Mth.cos(Mth.TWO_PI * phase) * grounded();
        }

        public float neckPitch() {
            float nod = walk * 0.05F * wave(2.0F, 0.0F) + trot * 0.025F * wave(2.0F, 0.25F) + gallop * 0.12F * wave(1.0F, 0.6F);
            return nod * grounded() - 0.06F * trot + 0.25F * gallop + 0.2F * rise * air;
        }

        public float reinSway() {
            float sway = walk * 0.06F * wave(2.0F, 0.0F) + trot * 0.09F * wave(2.0F, 0.25F) + gallop * 0.2F * wave(1.0F, 0.6F);
            return -sway * grounded();
        }

        public float neckYaw() {
            return 0.3F * lean + 0.3F * pivot;
        }

        public float tailStream() {
            return 0.05F * walk + 0.3F * trot + 0.95F * gallop;
        }

        public float tailSway() {
            return (walk + trot) * 0.1F * wave(1.0F, 0.0F) - 0.3F * lean - 0.25F * pivot;
        }
    }
}
