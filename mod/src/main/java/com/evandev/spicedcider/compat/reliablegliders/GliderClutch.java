package com.evandev.spicedcider.compat.reliablegliders;

import com.evandev.reliable_gliders.api.GlidingState;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

public final class GliderClutch {
    private static final int DURATION = 40;
    private static final double DESCENT = -0.35;
    private static final double DRAG = 0.95;
    private static final Map<Player, State> STATES = Collections.synchronizedMap(new WeakHashMap<>());
    private static MethodHandle isExhausted;
    private static boolean lookedUp;

    private static final class State {
        boolean glidedThisFall;
        boolean used;
        int endTick = -1;
        boolean jumpHeld;
        boolean holding;
    }

    public static boolean enabled() {
        return SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.gliderClutch, false);
    }

    public static boolean active(Player player) {
        State state = STATES.get(player);
        return state != null && state.endTick >= player.tickCount;
    }

    public static boolean holdsOpen(Player player) {
        if (!enabled()) return false;
        State state = STATES.get(player);
        if (state == null) return false;
        if (!canGlide(player)) {
            state.endTick = -1;
            return false;
        }
        if (state.endTick >= player.tickCount) {
            GlidingState.setGliding(player, true);
            return true;
        }
        return false;
    }

    public static void serverReopen(Player player) {
        if (!enabled() || !exhausted(player) || !canGlide(player)) return;
        State state = STATES.computeIfAbsent(player, p -> new State());
        if (state.used || state.endTick >= player.tickCount) return;
        state.used = true;
        state.endTick = player.tickCount + DURATION;
    }

    public static void tickLocal(Player player, boolean jumpDown) {
        State state = STATES.computeIfAbsent(player, p -> new State());
        boolean grounded = !airborne(player);
        if (grounded) {
            state.glidedThisFall = false;
            state.used = false;
            state.endTick = -1;
        }
        boolean gliding = GlidingState.wasGliding(player);
        if (gliding) state.glidedThisFall = true;
        boolean available = state.glidedThisFall && !gliding && !grounded && !state.used && exhausted(player);
        boolean pressed = jumpDown && !state.jumpHeld;
        state.jumpHeld = jumpDown;
        boolean holding = !GlidingState.getGliderStack(player).isEmpty();
        boolean drawn = holding && !state.holding;
        state.holding = holding;
        if ((pressed || drawn) && available && enabled() && canGlide(player)) {
            state.used = true;
            state.endTick = player.tickCount + DURATION;
        }
    }

    public static void tickServer(Player player) {
        State state = STATES.get(player);
        if (state != null && !airborne(player)) {
            state.used = false;
            state.endTick = -1;
        }
    }

    public static void steer(Player player) {
        if (!active(player)) return;
        Vec3 motion = player.getDeltaMovement();
        player.setDeltaMovement(motion.x * DRAG, DESCENT, motion.z * DRAG);
    }

    private static boolean airborne(Player player) {
        return !player.onGround() && !player.isInWater() && !player.onClimbable() && !player.isPassenger()
                && !player.getAbilities().flying && !player.isFallFlying();
    }

    private static boolean canGlide(Player player) {
        return airborne(player) && !player.isSpectator() && !GlidingState.getGliderStack(player).isEmpty();
    }

    private static boolean exhausted(Player player) {
        if (!lookedUp) {
            lookedUp = true;
            try {
                Class<?> api = Class.forName("com.evandev.modest_meals.api.StaminaApi");
                isExhausted = MethodHandles.publicLookup().findStatic(api, "isExhausted", MethodType.methodType(boolean.class, Player.class));
            } catch (ReflectiveOperationException ignored) {
                isExhausted = null;
            }
        }
        if (isExhausted == null) return false;
        try {
            return (boolean) isExhausted.invokeExact(player);
        } catch (Throwable e) {
            return false;
        }
    }
}
