package com.evandev.spicedcider.client.hunger;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.resources.ResourceLocation;

public final class HungerSprites {
    public static final ResourceLocation EMPTY = id("hud/hunger/empty");
    public static final ResourceLocation HALF = id("hud/hunger/half");
    public static final ResourceLocation FULL = id("hud/hunger/full");
    public static final ResourceLocation FLASH = id("hud/hunger/flash");

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, path);
    }
}
