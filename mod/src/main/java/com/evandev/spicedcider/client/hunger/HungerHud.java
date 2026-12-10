package com.evandev.spicedcider.client.hunger;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.modestmeals.HungerPreview;
import com.evandev.spicedcider.compat.raised.RaisedLayers;
import com.evandev.spicedcider.content.food.hunger.Hunger;
import com.evandev.spicedcider.content.food.hunger.HungerData;
import com.evandev.spicedcider.networking.HungerPayload;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.Optional;

public final class HungerHud {
    private static final int FLASH_TICKS = 12;
    private static int flashTicks;
    private static int flashCap;
    private static boolean useWasDown;
    private static int pendingFlash;

    public static void receive(HungerPayload payload) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        HungerData data = Hunger.get(player);
        data.pips = payload.pips();
        data.adrenaline = payload.adrenaline();
        data.feeding = payload.feeding();
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || !Hunger.enabled() || minecraft.options.hideGui) return;
        if (minecraft.gameMode == null || !minecraft.gameMode.canHurtPlayer()) return;
        if (!(minecraft.getCameraEntity() instanceof Player)) return;
        Entity vehicle = player.getVehicle();
        if (vehicle instanceof LivingEntity living && living.showVehicleHealth()) return;

        HungerData data = Hunger.get(player);
        int max = Hunger.settings().max();
        int pips = Hunger.shown(player);
        Optional<HungerPreview.Food> preview = HungerPreview.of(player);
        int previewPips = preview.filter(food -> pips < food.cap())
                .map(food -> Math.min(food.cap(), Mth.ceil(data.pips + food.pips() - 0.001F))).orElse(pips);
        float missing = player.getMaxHealth() - player.getHealth();
        boolean shaking = data.adrenaline > 0 && pips > 0 && (data.feeding ? missing > 0 : missing > Hunger.settings().scratchHealth());
        int ticks = minecraft.gui.getGuiTicks();
        float pulse = 0.6F + 0.2F * Mth.sin((ticks + delta.getGameTimeDeltaPartialTick(false)) * 0.3F);

        int right = graphics.guiWidth() / 2 + 91;
        int top = graphics.guiHeight() - minecraft.gui.rightHeight;
        RenderSystem.enableBlend();
        int slots = Mth.ceil(max / 2.0F);
        int heldCap = preview.map(HungerPreview.Food::cap).orElse(0);
        int[] ys = new int[slots];
        for (int i = 0; i < slots; i++) {
            ys[i] = top;
            if (shaking) ys[i] += Math.floorMod(Mth.murmurHash3Mixer(ticks / 2 * 31 + i), 3) - 1;
            graphics.blitSprite(HungerSprites.EMPTY, right - i * 8 - 9, ys[i], 9, 9);
        }
        for (int i = 0; i < slots; i++) {
            int first = i * 2 + 1;
            int x = right - i * 8 - 9;
            int y = ys[i];

            if (first < heldCap) graphics.blitSprite(HungerSprites.CAP, x, y, 9, 9);
            if (pips > first) {
                graphics.blitSprite(HungerSprites.FULL, x, y, 9, 9);
            } else {
                if (previewPips >= first) {
                    graphics.setColor(1.0F, 1.0F, 1.0F, pulse);
                    graphics.blitSprite(previewPips > first ? HungerSprites.FULL : HungerSprites.HALF, x, y, 9, 9);
                    graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                }
                if (pips == first) graphics.blitSprite(HungerSprites.HALF, x, y, 9, 9);
            }
            if (flashTicks > 0 && first < flashCap && (flashTicks / 3) % 2 == 0) {
                graphics.blitSprite(HungerSprites.FLASH, x, y, 9, 9);
            }
        }
        RenderSystem.disableBlend();
        minecraft.gui.rightHeight += 10;
    }

    @EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static class Layers {
        @SubscribeEvent
        public static void register(RegisterGuiLayersEvent event) {
            ResourceLocation layer = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "hunger");
            event.registerBelow(VanillaGuiLayers.FOOD_LEVEL, layer, HungerHud::render);
            if (ModList.get().isLoaded("raised")) RaisedLayers.linkToHotbar(layer);
        }
    }

    @EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
    public static class Ticks {
        @SubscribeEvent
        public static void tick(ClientTickEvent.Post event) {
            Minecraft minecraft = Minecraft.getInstance();
            LocalPlayer player = minecraft.player;
            if (player == null || !Hunger.enabled()) return;
            HungerData data = Hunger.get(player);
            if (data.adrenaline > 0 && !minecraft.isPaused()) data.adrenaline--;
            if (flashTicks > 0) flashTicks--;
            boolean useDown = minecraft.options.keyUse.isDown() && minecraft.screen == null;
            if (useDown && !useWasDown && !player.getAbilities().invulnerable) pendingFlash = 2;
            if (pendingFlash > 0 && --pendingFlash == 0 && useDown && !player.isUsingItem()) {
                HungerPreview.of(player).filter(food -> Hunger.shown(player) >= food.cap()).ifPresent(food -> {
                    flashTicks = FLASH_TICKS;
                    flashCap = food.cap();
                });
            }
            useWasDown = useDown;
        }
    }
}
