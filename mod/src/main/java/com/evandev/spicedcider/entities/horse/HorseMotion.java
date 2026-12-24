package com.evandev.spicedcider.entities.horse;

import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.entity.LivingEntity;
import com.evandev.spicedcider.mixin.minecraft.LivingEntityJumpingAccessor;
import com.evandev.spicedcider.entities.vehicle.VehicleHitch;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.player.Player;

public class HorseMotion {
    public static final float IDLE_TURN_SPEED = 8.0F;
    public static final float WALK_TURN_SPEED = 7.0F;
    public static final double SHORTEST_STROLL = 2.5;

    private static final float MAX_LOOK = 85.0F;
    private static final int SHORTEST_REAR = 14;
    private static final int LONGEST_REAR = 32;
    private static final double STILL = 0.04;
    private static final float TROT_PACE = 0.6F;
    private static final float GALLOP_PACE = 1.0F;
    private static final float START_PACE = 0.15F;
    private static final float SPEED_UP = 0.05F;
    private static final float SLOW_DOWN = 0.1F;
    private static final float STANDING_TURN = 5.5F;
    private static final float TROT_TURN = 4.5F;
    private static final float GALLOP_TURN = 3.0F;
    private static final float TURN_ACCELERATION = 0.8F;
    private static final float BACKING_THRUST = -0.4F;
    private static final float DEAD_ZONE = 0.01F;
    private static final float FULL_INPUT = 0.98F;

    private static float localViewStep;
    private static int localViewTick = -1;

    private float pace;
    private float turn;
    private float carriedTurn;
    private boolean rearing;
    private boolean rearSpent;
    private int rearTicks;
    private double lastX;
    private double lastZ;
    private boolean still;

    public static boolean isHorse(Entity entity) {
        return entity instanceof AbstractHorse && !(entity instanceof Camel) && !(entity instanceof Llama);
    }

    public static boolean isRealistic(Entity entity) {
        return isHorse(entity) && SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.realisticHorses, false);
    }

    public static HorseMotion of(AbstractHorse horse) {
        return ((HorseMotionHolder) horse).spicedcider$motion();
    }

    public static void limitView(Entity rider, float forward) {
        rider.yRotO -= clampView(rider, forward);
    }

    public static void carryView(Entity rider, float turned, float forward) {
        if (turned != 0.0F) {
            rider.setYRot(rider.getYRot() + turned);
            rider.setYHeadRot(rider.getYHeadRot() + turned);
        }
        if (!(rider instanceof Player player) || !player.isLocalPlayer()) return;
        float step = turned - clampView(rider, forward);
        localViewStep = localViewTick == rider.tickCount ? localViewStep + step : step;
        localViewTick = rider.tickCount;
    }

    public static float localView(Player rider, float partialTick) {
        float step = localViewTick == rider.tickCount ? localViewStep : 0.0F;
        return rider.getYRot() - step * (1.0F - partialTick);
    }

    private static float clampView(Entity rider, float forward) {
        float look = Mth.wrapDegrees(rider.getYRot() - forward);
        float excess = look - Mth.clamp(look, -MAX_LOOK, MAX_LOOK);
        if (excess != 0.0F) {
            rider.setYRot(rider.getYRot() - excess);
            rider.setYHeadRot(rider.getYRot());
        }
        return excess;
    }

    public static float thrust(float forward) {
        return Math.abs(forward) < DEAD_ZONE ? 0.0F : forward > 0.0F ? 1.0F : BACKING_THRUST;
    }

    public float steer(float yaw, float strafe, float forward, boolean sprinting) {
        if (rearing) {
            strafe = 0.0F;
            forward = 0.0F;
        }
        boolean moving = Math.abs(forward) >= DEAD_ZONE;
        float wantedPace = !moving ? 0.0F : sprinting && forward > 0.0F ? GALLOP_PACE : TROT_PACE;
        if (moving) pace = Math.max(pace, START_PACE);
        pace = wantedPace > pace ? Math.min(wantedPace, pace + SPEED_UP) : Math.max(wantedPace, pace - SLOW_DOWN);

        float limit = pace < TROT_PACE
                ? Mth.lerp(pace / TROT_PACE, STANDING_TURN, TROT_TURN)
                : Mth.lerp((pace - TROT_PACE) / (GALLOP_PACE - TROT_PACE), TROT_TURN, GALLOP_TURN);
        float wantedTurn = Math.abs(strafe) < DEAD_ZONE ? 0.0F : -Mth.clamp(strafe / FULL_INPUT, -1.0F, 1.0F) * limit;
        turn = Mth.approach(turn, wantedTurn, TURN_ACCELERATION);
        carriedTurn += turn;
        return yaw + turn;
    }

    public static Vec3 rearedSeatShift(double seatHeight, float rear) {
        double up = seatHeight * 0.38;
        double ahead = seatHeight * 0.235;
        float angle = rear * Mth.PI / 4.0F;
        double cos = Mth.cos(angle);
        double sin = Mth.sin(angle);
        return new Vec3(0.0, up * cos + ahead * sin - up, ahead * cos - up * sin - ahead);
    }

    public boolean isRearing() {
        return rearing;
    }

    public boolean wouldRear(AbstractHorse horse, LivingEntity rider) {
        return rearing || still && Math.abs(rider.zza) < DEAD_ZONE && horse.onGround() && !horse.isInWater()
                && horse.isSaddled() && VehicleHitch.vehicleOf(horse) == null;
    }

    public void tickRear(AbstractHorse horse, @Nullable LivingEntity rider) {
        double dx = horse.getX() - lastX;
        double dz = horse.getZ() - lastZ;
        still = dx * dx + dz * dz < STILL * STILL;
        lastX = horse.getX();
        lastZ = horse.getZ();

        boolean held = rider != null && ((LivingEntityJumpingAccessor) rider).spicedcider$isJumping();
        if (rearing) {
            rearTicks++;
            boolean done = rearTicks >= LONGEST_REAR || !held && rearTicks >= SHORTEST_REAR;
            if (rider == null || done || !horse.onGround() || Math.abs(rider.zza) >= DEAD_ZONE) rearing = false;
        } else if (held && !rearSpent && wouldRear(horse, rider)) {
            rearing = true;
            rearTicks = 0;
        }
        rearSpent = held;
    }

    public float takeCarriedTurn() {
        float carried = carriedTurn;
        carriedTurn = 0.0F;
        return carried;
    }

    public float pace() {
        return pace;
    }

    public void stop() {
        pace = 0.0F;
        turn = 0.0F;
        carriedTurn = 0.0F;
    }
}
