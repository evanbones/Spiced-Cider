package com.evandev.spicedcider.client.mixing;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.manuallabour.SpoonStirRender;
import com.evandev.spicedcider.networking.BasinStirPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class BasinStirClient {
    private static final TagKey<Item> SPOONS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("manual_labour", "ladles"));
    private static final float SPEED = 12.0F;
    private static final Map<BlockPos, Stir> STIRS = new ConcurrentHashMap<>();

    private static final class Stir {
        ItemStack spoon;
        float angle;
        float velocity;
        float speed = 1.0F;

        Stir(ItemStack spoon) {
            this.spoon = spoon;
        }

        void tick() {
            this.velocity += (SPEED * this.speed - this.velocity) * 0.25F;
            this.angle += this.velocity;
        }
    }

    public static void receive(BasinStirPayload payload) {
        if (payload.spoon().isEmpty()) {
            STIRS.remove(payload.pos());
            return;
        }
        Stir stir = STIRS.computeIfAbsent(payload.pos().immutable(), pos -> new Stir(payload.spoon()));
        stir.spoon = payload.spoon();
        stir.speed = payload.speed();
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!STIRS.isEmpty() && !minecraft.options.keyUse.isDown() && minecraft.hitResult instanceof BlockHitResult blockHit
                && blockHit.getType() == HitResult.Type.BLOCK && minecraft.player != null && minecraft.player.isHolding(stack -> stack.is(SPOONS))) {
            STIRS.remove(blockHit.getBlockPos());
        }
        STIRS.values().forEach(Stir::tick);
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        STIRS.clear();
    }

    public static void renderIn(BlockPos pos, float partial, PoseStack poseStack, MultiBufferSource buffer, int light) {
        if (STIRS.isEmpty() || !ModList.get().isLoaded("manual_labour")) return;
        Stir stir = STIRS.get(pos);
        if (stir == null) return;
        SpoonStirRender.render(stir.spoon, stir.angle + partial * stir.velocity, poseStack, buffer, light, OverlayTexture.NO_OVERLAY);
    }

    @SubscribeEvent
    public static void hideHand(RenderHandEvent event) {
        if (!event.getItemStack().is(SPOONS)) {
            return;
        }
        HitResult hit = Minecraft.getInstance().hitResult;
        if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
            Stir stir = STIRS.get(blockHit.getBlockPos());
            if (stir != null) {
                event.setCanceled(true);
            }
        }
    }
}
