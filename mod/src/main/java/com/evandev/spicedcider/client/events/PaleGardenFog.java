package com.evandev.spicedcider.client.events;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.content.worldgen.PaleGarden;
import com.mojang.blaze3d.shaders.FogShape;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class PaleGardenFog {
    private static final float FOG_START = 0.0F;
    private static final float FOG_END = 22.0F;
    private static final float TRANSITION_SECONDS = 1.25F;
    private static final float HEART_FULL_DISTANCE = 6.0F;
    private static final float HEART_FADE_DISTANCE = 32.0F;
    private static final int SCAN_INTERVAL = 10;
    private static final int SCAN_CHUNK_RADIUS = 2;
    private static final int FOG_COLOR = 0x817770;
    private static final ResourceLocation CREAKING_HEART = ResourceLocation.withDefaultNamespace("creaking_heart");
    private static final ResourceLocation STRIPPED_CREAKING_HEART = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "stripped_creaking_heart");

    private static float weight;
    private static float greyWeight;
    private static long lastNanos;
    private static WeakReference<ClientLevel> lastLevel = new WeakReference<>(null);
    private static float fogStart = Float.MAX_VALUE;
    private static float fogEnd = Float.MAX_VALUE;

    private static List<BlockPos> hearts = List.of();
    private static List<BlockPos> awakeHearts = List.of();
    private static WeakReference<ClientLevel> heartLevel = new WeakReference<>(null);
    private static Block heartBlock;
    private static Block strippedHeartBlock;
    private static Property<?> heartState;

    public static float fogStart() {
        return fogStart;
    }

    public static float fogEnd() {
        return fogEnd;
    }

    public static float weight() {
        return weight;
    }

    public static float greyWeight() {
        return greyWeight;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || !SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.creakingHeartFog, false)) {
            hearts = List.of();
            awakeHearts = List.of();
            return;
        }
        if (heartLevel.get() != level) {
            heartLevel = new WeakReference<>(level);
            hearts = List.of();
            awakeHearts = List.of();
        } else if (level.getGameTime() % SCAN_INTERVAL != 0) {
            return;
        }
        Block block = heartBlock();
        if (block == Blocks.AIR) return;

        BlockPos center = minecraft.gameRenderer.getMainCamera().getBlockPosition();
        int chunkX = SectionPos.blockToSectionCoord(center.getX());
        int chunkZ = SectionPos.blockToSectionCoord(center.getZ());
        List<BlockPos> found = new ArrayList<>();
        List<BlockPos> awake = new ArrayList<>();
        for (int dx = -SCAN_CHUNK_RADIUS; dx <= SCAN_CHUNK_RADIUS; dx++) {
            for (int dz = -SCAN_CHUNK_RADIUS; dz <= SCAN_CHUNK_RADIUS; dz++) {
                LevelChunk chunk = level.getChunkSource().getChunk(chunkX + dx, chunkZ + dz, false);
                if (chunk == null) continue;
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    BlockPos pos = blockEntity.getBlockPos();
                    if (Math.abs(pos.getY() - center.getY()) > HEART_FADE_DISTANCE) continue;
                    BlockState state = blockEntity.getBlockState();
                    if (state.is(block) || state.is(strippedHeartBlock)) {
                        found.add(pos.immutable());
                        if (isAwake(state)) awake.add(pos.immutable());
                    }
                }
            }
        }
        hearts = found;
        awakeHearts = awake;
    }

    private static Block heartBlock() {
        if (heartBlock == null) {
            heartBlock = BuiltInRegistries.BLOCK.getOptional(CREAKING_HEART).orElse(Blocks.AIR);
            strippedHeartBlock = BuiltInRegistries.BLOCK.getOptional(STRIPPED_CREAKING_HEART).orElse(Blocks.AIR);
            heartState = heartBlock.getStateDefinition().getProperty("creaking_heart_state");
        }
        return heartBlock;
    }

    private static boolean isAwake(BlockState state) {
        return heartState != null && "awake".equals(name(heartState, state));
    }

    private static <T extends Comparable<T>> String name(Property<T> property, BlockState state) {
        return state.hasProperty(property) ? property.getName(state.getValue(property)) : "";
    }

    private static float heartProximity(List<BlockPos> positions, Vec3 camera) {
        double nearest = Double.MAX_VALUE;
        for (BlockPos pos : positions) {
            nearest = Math.min(nearest, pos.getCenter().distanceToSqr(camera));
        }
        if (nearest == Double.MAX_VALUE) return 0.0F;
        float distance = (float) Math.sqrt(nearest);
        float t = Mth.clamp((distance - HEART_FULL_DISTANCE) / (HEART_FADE_DISTANCE - HEART_FULL_DISTANCE), 0.0F, 1.0F);
        return 1.0F - t * t * (3.0F - 2.0F * t);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || event.getType() != FogType.NONE) return;

        Camera camera = event.getCamera();
        float target = heartProximity(hearts, camera.getPosition());
        float greyTarget = heartProximity(awakeHearts, camera.getPosition());
        long now = System.nanoTime();
        if (lastLevel.get() != level || lastNanos == 0) {
            lastLevel = new WeakReference<>(level);
            weight = target;
            greyWeight = greyTarget;
        } else {
            float seconds = Math.min((now - lastNanos) / 1.0E9F, 1.0F);
            float blend = 1.0F - (float) Math.exp(-seconds / (TRANSITION_SECONDS / 3.0F));
            weight += (target - weight) * blend;
            greyWeight += (greyTarget - greyWeight) * blend;
        }
        lastNanos = now;
        if (weight < 0.001F) {
            fogStart = Float.MAX_VALUE;
            fogEnd = Float.MAX_VALUE;
            return;
        }

        float baseFar = Math.max(event.getFarPlaneDistance(), FOG_END);
        float far = 1.0F / Mth.lerp(weight, 1.0F / baseFar, 1.0F / FOG_END);
        float startRatio = Mth.lerp(weight, event.getNearPlaneDistance() / baseFar, FOG_START / FOG_END);
        event.setNearPlaneDistance(far * startRatio);
        event.setFarPlaneDistance(far);
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
        fogStart = far * startRatio;
        fogEnd = far;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || weight < 0.001F || event.getCamera().getFluidInCamera() != FogType.NONE) return;
        if (PaleGarden.contains(level, event.getCamera().getBlockPosition())) return;
        float daylight = Mth.clamp(Mth.cos(level.getTimeOfDay((float) event.getPartialTick()) * Mth.TWO_PI) * 2.0F + 0.5F, 0.0F, 1.0F);
        Vec3 color = level.effects().getBrightnessDependentFogColor(Vec3.fromRGB24(FOG_COLOR), daylight);
        event.setRed(Mth.lerp(weight, event.getRed(), (float) color.x));
        event.setGreen(Mth.lerp(weight, event.getGreen(), (float) color.y));
        event.setBlue(Mth.lerp(weight, event.getBlue(), (float) color.z));
    }
}
