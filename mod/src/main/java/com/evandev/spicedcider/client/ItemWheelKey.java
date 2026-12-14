package com.evandev.spicedcider.client;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.client.gui.ItemWheel;
import com.evandev.spicedcider.compat.clutternomore.ShapeWheel;
import com.evandev.spicedcider.compat.supplementaries.SelectableContainerWheel;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class ItemWheelKey {
    public static final KeyMapping OPEN = new KeyMapping("key.spicedcider.item_wheel", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_LEFT_ALT), "key.categories.inventory");

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(OPEN);
    }

    public static boolean isHeld() {
        if (OPEN.isDown()) return true;
        InputConstants.Key key = OPEN.getKey();
        if (key == InputConstants.UNKNOWN) return false;
        long window = Minecraft.getInstance().getWindow().getWindow();
        if (key.getType() == InputConstants.Type.MOUSE) return GLFW.glfwGetMouseButton(window, key.getValue()) == GLFW.GLFW_PRESS;
        return InputConstants.isKeyDown(window, key.getValue());
    }

    public static boolean matches(int keyCode) {
        InputConstants.Key key = OPEN.getKey();
        return key.getType() == InputConstants.Type.KEYSYM && key.getValue() == keyCode;
    }

    public static boolean matches(InputConstants.Key key) {
        return OPEN.getKey().equals(key);
    }

    public static boolean opensToolboxes(int keyCode) {
        if (!ItemWheel.enabled() || !matches(keyCode)) return false;
        Minecraft minecraft = Minecraft.getInstance();
        if (ModList.get().isLoaded("supplementaries") && SelectableContainerWheel.heldHand(minecraft.player) != null) return false;
        return !ModList.get().isLoaded("clutternomore") || !ShapeWheel.enabled() || !ShapeWheel.claimsHeldItem();
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (ModList.get().isLoaded("supplementaries")) SelectableContainerWheel.tickKey(ItemWheel.enabled() && isHeld());
    }
}
