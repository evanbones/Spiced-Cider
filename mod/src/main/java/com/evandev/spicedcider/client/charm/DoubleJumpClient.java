package com.evandev.spicedcider.client.charm;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.charm.DoubleJump;
import com.evandev.spicedcider.networking.DoubleJumpPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class DoubleJumpClient {
    private static boolean jumpWasDown;
    private static boolean used;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) return;
        boolean jumpDown = minecraft.options.keyJump.isDown();
        if (player.onGround() || player.isInWater() || player.onClimbable()) used = false;
        if (jumpDown && !jumpWasDown && !used && minecraft.screen == null && DoubleJump.canJump(player)) {
            used = true;
            Vec3 motion = player.getDeltaMovement();
            player.setDeltaMovement(motion.x, player.getAttributeValue(Attributes.JUMP_STRENGTH) + player.getJumpBoostPower(), motion.z);
            if (player.isSprinting()) {
                float yaw = player.getYRot() * ((float) Math.PI / 180F);
                player.setDeltaMovement(player.getDeltaMovement().add(-Math.sin(yaw) * 0.2, 0.0, Math.cos(yaw) * 0.2));
            }
            player.resetFallDistance();
            for (int i = 0; i < 12; i++) {
                double angle = i * Math.PI * 2 / 12;
                player.level().addParticle(ParticleTypes.CLOUD, player.getX() + Math.cos(angle) * 0.4, player.getY(), player.getZ() + Math.sin(angle) * 0.4, Math.cos(angle) * 0.05, -0.02, Math.sin(angle) * 0.05);
            }
            PacketDistributor.sendToServer(DoubleJumpPayload.INSTANCE);
        }
        jumpWasDown = jumpDown;
    }
}
