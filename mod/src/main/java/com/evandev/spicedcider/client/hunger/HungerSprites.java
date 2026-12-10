package com.evandev.spicedcider.client.hunger;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.food.hunger.Hunger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;

public final class HungerSprites {
    public static final ResourceLocation EMPTY = id("hud/hunger/empty");
    public static final ResourceLocation HALF = id("hud/hunger/half");
    public static final ResourceLocation FULL = id("hud/hunger/full");
    public static final ResourceLocation FLASH = id("hud/hunger/flash");
    public static final ResourceLocation CAP = id("hud/hunger/cap");
    private static final int FED_TINT = 0xB4FF8C;
    private static final int HUNGRY_TINT = 0xFFA878;

    public static int staminaTint(ResourceLocation sprite) {
        if (!"modest_meals".equals(sprite.getNamespace()) || !Hunger.enabled()) return -1;
        String path = sprite.getPath();
        if (!path.equals("hud/stamina_level") && !path.equals("hud/stamina_level_half")) return -1;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return -1;
        return switch (Hunger.band(player)) {
            case FAST -> FED_TINT;
            case SLOW -> HUNGRY_TINT;
            case NORMAL -> -1;
        };
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, path);
    }
}
