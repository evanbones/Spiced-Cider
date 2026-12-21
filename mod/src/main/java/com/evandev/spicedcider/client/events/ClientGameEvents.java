package com.evandev.spicedcider.client.events;

import com.evandev.spicedcider.client.windfx.shader.FoliageShader;
import com.evandev.spicedcider.compat.sodium.WaterDepthFog;
import com.evandev.spicedcider.entities.pathfinder.PathfinderQuillSync;
import com.evandev.spicedcider.client.SceneEntities;
import com.evandev.spicedcider.content.loot.LootDisplays;
import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.client.music.DeathSoundInstance;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.registry.ModSounds;
import com.evandev.spicedcider.registry.ModItems;
import com.evandev.spicedcider.content.block.FirefliesBlock;
import net.minecraft.client.Minecraft;
import com.evandev.spicedcider.content.handler.ServerLeakEvents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class ClientGameEvents {
    private static boolean wasDead = false;

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ServerLeakEvents.onClientLoggedOut();
        SceneEntities.clear();
        LootDisplays.clearReceived();
        PathfinderQuillSync.clearReceived();
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        FirefliesBlock.markersVisible = client.player != null && (client.player.getMainHandItem().is(ModItems.FIREFLY) || client.player.getOffhandItem().is(ModItems.FIREFLY));
        if (FoliageShader.SODIUM) WaterDepthFog.tick();
        if (!SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.customDeathSound, false)) return;

        Minecraft mc = Minecraft.getInstance();

        if (mc.player != null) {
            boolean isDead = mc.player.isDeadOrDying();

            if (isDead && !wasDead) {
                DeathSoundInstance deathSound = new DeathSoundInstance(ModSounds.PLAYER_DEATH.get(), 200);
                mc.getSoundManager().play(deathSound);
            }
            wasDead = isDead;
        } else {
            wasDead = false;
        }
    }
}