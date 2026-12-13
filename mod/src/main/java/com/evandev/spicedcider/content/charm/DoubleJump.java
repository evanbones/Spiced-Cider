package com.evandev.spicedcider.content.charm;

import com.evandev.spicedcider.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

public class DoubleJump {

    public static boolean canJump(Player player) {
        return !player.onGround() && !player.isPassenger() && !player.getAbilities().flying && !player.isFallFlying()
                && !player.isInWater() && !player.isInLava() && !player.onClimbable() && !player.isSpectator()
                && Charms.isWearing(player, ModItems.SKYWARD_FLASK.get());
    }

    public static void onServer(ServerPlayer player) {
        if (!canJump(player)) return;
        player.resetFallDistance();
        ServerLevel level = player.serverLevel();
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BREEZE_JUMP, SoundSource.PLAYERS, 0.6F, 1.2F + player.getRandom().nextFloat() * 0.2F);
        level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY(), player.getZ(), 12, 0.3, 0.05, 0.3, 0.02);
    }
}
