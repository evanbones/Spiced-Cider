package com.evandev.spicedcider.client.fishing;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

public final class FishingLineSmoothing {
    private static final float CROUCH_OFFSET = -0.1875F;
    private static final Map<Player, State> STATES = new WeakHashMap<>();

    private static final class State {
        int tick;
        float eyeO;
        float eye;
        float crouchO;
        float crouch;
    }

    private static State state(Player player) {
        State state = STATES.get(player);
        float eye = player.getEyeHeight();
        float crouch = player.isCrouching() ? 1.0F : 0.0F;
        if (state == null) {
            state = new State();
            STATES.put(player, state);
            state.tick = player.tickCount;
            state.eyeO = state.eye = eye;
            state.crouchO = state.crouch = crouch;
            return state;
        }
        int steps = player.tickCount - state.tick;
        if (steps < 0 || steps > 20) {
            state.eyeO = state.eye = eye;
            state.crouchO = state.crouch = crouch;
        } else {
            for (int i = 0; i < steps; i++) {
                state.eyeO = state.eye;
                state.eye += (eye - state.eye) * 0.5F;
                state.crouchO = state.crouch;
                state.crouch += (crouch - state.crouch) * 0.5F;
            }
        }
        state.tick = player.tickCount;
        return state;
    }

    public static float eyeHeight(Player player, float partialTick) {
        State state = state(player);
        return Mth.lerp(partialTick, state.eyeO, state.eye);
    }

    public static float crouchOffset(Player player, float partialTick) {
        State state = state(player);
        return CROUCH_OFFSET * Mth.lerp(partialTick, state.crouchO, state.crouch);
    }

    public static Vec3 firstPerson(Vec3 eyePosition, Player player) {
        Minecraft minecraft = Minecraft.getInstance();
        Camera camera = minecraft.gameRenderer.getMainCamera();
        if (!camera.isInitialized() || camera.isDetached() || camera.getEntity() != player) return eyePosition;
        return camera.getPosition();
    }

    public static Vec3 thirdPerson(Vec3 eyePosition, Player player, float partialTick) {
        double eye = eyeHeight(player, partialTick) - player.getEyeHeight();
        double crouch = crouchOffset(player, partialTick) - (player.isCrouching() ? CROUCH_OFFSET : 0.0F);
        return eyePosition.add(0.0, eye + crouch, 0.0);
    }
}
