package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.client.hud.AirRowCount;
import com.evandev.spicedcider.content.food.hunger.Hunger;
import com.evandev.spicedcider.content.handler.TurtleHelmetAirEvents;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import com.evandev.spicedcider.registry.ModSounds;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiAirBubblesMixin {
    @Unique
    private static final ResourceLocation SPICEDCIDER$AIR = ResourceLocation.withDefaultNamespace("hud/air");
    @Unique
    private static final ResourceLocation SPICEDCIDER$AIR_BURSTING = ResourceLocation.withDefaultNamespace("hud/air_bursting");
    @Unique
    private static final ResourceLocation SPICEDCIDER$AIR_EMPTY = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "hud/air_empty");
    @Unique
    private static final ResourceLocation SPICEDCIDER$TURTLE_AIR = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "hud/turtle_air");
    @Unique
    private static final ResourceLocation SPICEDCIDER$TURTLE_AIR_BURSTING = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "hud/turtle_air_bursting");

    @Shadow
    public int rightHeight;
    @Shadow
    public int leftHeight;
    @Shadow
    private int tickCount;
    @Shadow
    @Final
    private RandomSource random;
    @Shadow
    @Final
    private Minecraft minecraft;

    @Unique
    private int spicedcider$lastPoppedBubble;

    @Shadow
    protected abstract Player getCameraPlayer();

    @Inject(method = "renderAirLevel", at = @At("HEAD"), cancellable = true)
    private void spicedcider$modernAirBubbles(GuiGraphics graphics, CallbackInfo ci) {
        ci.cancel();
        Player player = this.getCameraPlayer();
        if (player == null) return;
        int maxAir = player.getMaxAirSupply();
        if (maxAir <= 0) return;
        int air = Mth.clamp(player.getAirSupply(), 0, maxAir);
        boolean underWater = player.isEyeInFluid(FluidTags.WATER);
        if (!underWater && air >= maxAir) return;

        this.minecraft.getProfiler().push("air");
        int bubbles = Math.max(1, Math.round(maxAir / (float) TurtleHelmetAirEvents.TICKS_PER_BUBBLE));
        int full = spicedcider$bubble(air, maxAir, -2, bubbles);
        int popping = spicedcider$bubble(air, maxAir, 0, bubbles);
        int remaining = spicedcider$bubble(air, maxAir, air != 0 && underWater ? 1 : 0, bubbles);
        boolean isPopping = full != popping;
        int row = Math.max(0, (Math.max(popping, 1) - 1) / 10);
        int base = row * 10;
        int emptyOfTen = 10 - spicedcider$bubble(air, maxAir, air != 0 && underWater ? 1 : 0, 10);
        if (!underWater) this.spicedcider$lastPoppedBubble = 0;

        boolean onLeft = Hunger.enabled();
        int right = graphics.guiWidth() / 2 + 91;
        int left = graphics.guiWidth() / 2 - 91;
        int y = graphics.guiHeight() - (onLeft ? this.leftHeight : this.rightHeight);
        RenderSystem.enableBlend();
        for (int slot = 1; slot <= 10; slot++) {
            int bubble = base + slot;
            int x = onLeft ? left + (slot - 1) * 8 : right - (slot - 1) * 8 - 9;
            if (bubble <= full) {
                graphics.blitSprite(spicedcider$fullSprite(row), x, y, 9, 9);
            } else if (isPopping && bubble == popping && underWater) {
                if (row > 0) graphics.blitSprite(spicedcider$fullSprite(row - 1), x, y, 9, 9);
                graphics.blitSprite(row == 0 ? SPICEDCIDER$AIR_BURSTING : SPICEDCIDER$TURTLE_AIR_BURSTING, x, y, 9, 9);
                spicedcider$playPop(player, bubble, emptyOfTen);
            } else if (row > 0) {
                graphics.blitSprite(spicedcider$fullSprite(row - 1), x, y, 9, 9);
            } else if (bubble > remaining) {
                int wobble = remaining == 0 && this.tickCount % 2 == 0 ? this.random.nextInt(2) : 0;
                graphics.blitSprite(SPICEDCIDER$AIR_EMPTY, x, y + wobble, 9, 9);
            }
        }
        AirRowCount.draw(graphics, onLeft ? left + 2 : right - 2, y, Math.max(popping, full), onLeft, this.minecraft);
        RenderSystem.disableBlend();
        if (onLeft) {
            this.leftHeight += 10;
        } else {
            this.rightHeight += 10;
        }
        this.minecraft.getProfiler().pop();
    }

    @Unique
    private static ResourceLocation spicedcider$fullSprite(int row) {
        return row == 0 ? SPICEDCIDER$AIR : SPICEDCIDER$TURTLE_AIR;
    }

    @Unique
    private static int spicedcider$bubble(int air, int maxAir, int offset, int bubbles) {
        return Mth.ceil((float) ((air + offset) * bubbles) / maxAir);
    }

    @Unique
    private void spicedcider$playPop(Player player, int bubble, int emptyOfTen) {
        if (this.spicedcider$lastPoppedBubble == bubble) return;
        float volume = 0.5F + 0.1F * Math.max(0, emptyOfTen - 3 + 1);
        float pitch = 1.0F + 0.1F * Math.max(0, emptyOfTen - 5 + 1);
        player.playSound(ModSounds.HUD_BUBBLE_POP.get(), volume, pitch);
        this.spicedcider$lastPoppedBubble = bubble;
    }
}
