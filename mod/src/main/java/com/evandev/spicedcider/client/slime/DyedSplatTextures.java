package com.evandev.spicedcider.client.slime;

import com.evandev.spicedcider.SpicedCider;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.FastColor;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class DyedSplatTextures implements ResourceManagerReloadListener {
    private static final Map<ResourceLocation, ResourceLocation> GRAY = new HashMap<>();

    public static ResourceLocation gray(ResourceLocation texture) {
        return GRAY.computeIfAbsent(texture, DyedSplatTextures::create);
    }

    private static ResourceLocation create(ResourceLocation texture) {
        Minecraft minecraft = Minecraft.getInstance();
        try (InputStream stream = minecraft.getResourceManager().open(texture)) {
            NativeImage image = NativeImage.read(stream);
            int brightest = 1;
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int pixel = image.getPixelRGBA(x, y);
                    if (FastColor.ABGR32.alpha(pixel) > 0) brightest = Math.max(brightest, brightness(pixel));
                }
            }
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int pixel = image.getPixelRGBA(x, y);
                    int value = brightness(pixel) * 255 / brightest;
                    image.setPixelRGBA(x, y, FastColor.ABGR32.color(FastColor.ABGR32.alpha(pixel), value, value, value));
                }
            }
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "dynamic/splat/" + texture.getNamespace() + "/" + texture.getPath());
            minecraft.getTextureManager().register(id, new DynamicTexture(image));
            return id;
        } catch (IOException e) {
            return texture;
        }
    }

    private static int brightness(int pixel) {
        return Math.max(FastColor.ABGR32.red(pixel), Math.max(FastColor.ABGR32.green(pixel), FastColor.ABGR32.blue(pixel)));
    }

    @Override
    public void onResourceManagerReload(ResourceManager manager) {
        GRAY.values().forEach(Minecraft.getInstance().getTextureManager()::release);
        GRAY.clear();
    }
}
