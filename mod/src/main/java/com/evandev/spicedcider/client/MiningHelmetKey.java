package com.evandev.spicedcider.client;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.item.HandLanternItem;
import com.evandev.spicedcider.content.item.MiningHelmetItem;
import com.evandev.spicedcider.networking.ToggleHelmetLightPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class MiningHelmetKey {
    public static final KeyMapping TOGGLE = new KeyMapping("key.spicedcider.toggle_helmet_light", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_H), "key.categories.gameplay");

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        while (TOGGLE.consumeClick()) {
            if (minecraft.player == null) continue;
            if (minecraft.player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof MiningHelmetItem || !HandLanternItem.beltLantern(minecraft.player).isEmpty()) {
                PacketDistributor.sendToServer(ToggleHelmetLightPayload.INSTANCE);
            }
        }
    }
}
