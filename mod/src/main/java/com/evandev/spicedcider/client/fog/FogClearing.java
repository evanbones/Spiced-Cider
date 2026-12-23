package com.evandev.spicedcider.client.fog;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class FogClearing {
    public static final int MAX_ZONES = 8;
    private static final ResourceLocation WAYWARD_LANTERN = ResourceLocation.fromNamespaceAndPath("redomesticate", "wayward_lantern");
    private static final int SCAN_TICKS = 20;
    private static final int GROW_TICKS = 60;
    private static final float INNER = 0.6F;
    private static final float HEIGHT_SCALE = 0.6F;

    private static final Map<BlockPos, Zone> zones = new HashMap<>();
    private static final float[] packed = new float[MAX_ZONES * 4];
    private static ClientLevel scannedLevel;
    private static int scanIn;

    static void reset() {
        zones.clear();
        scannedLevel = null;
        scanIn = 0;
    }

    static void tick(ClientLevel level, Vec3 camera) {
        boolean snap = level != scannedLevel;
        if (snap) {
            reset();
            scannedLevel = level;
        }
        if (--scanIn <= 0) {
            scanIn = SCAN_TICKS;
            scan(level, camera, snap);
        }
        zones.values().removeIf(zone -> {
            zone.previous = zone.growth;
            zone.growth = Mth.clamp(zone.growth + (zone.present ? 1.0F : -1.0F) / GROW_TICKS, 0.0F, 1.0F);
            return !zone.present && zone.growth <= 0.0F;
        });
    }

    private static void scan(ClientLevel level, Vec3 camera, boolean snap) {
        Block lantern = radius() <= 0 ? null : BuiltInRegistries.BLOCK.getOptional(WAYWARD_LANTERN).orElse(null);
        Set<BlockPos> found = new HashSet<>();
        if (lantern != null) {
            int chunks = Minecraft.getInstance().options.getEffectiveRenderDistance();
            int centerX = Mth.floor(camera.x) >> 4;
            int centerZ = Mth.floor(camera.z) >> 4;
            for (int z = centerZ - chunks; z <= centerZ + chunks; z++) {
                for (int x = centerX - chunks; x <= centerX + chunks; x++) {
                    LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                    if (chunk == null) continue;
                    for (BlockEntity entity : chunk.getBlockEntities().values()) {
                        if (entity.getBlockState().is(lantern)) found.add(entity.getBlockPos());
                    }
                }
            }
        }
        zones.forEach((pos, zone) -> zone.present = found.contains(pos));
        for (BlockPos pos : found) {
            zones.computeIfAbsent(pos.immutable(), key -> new Zone(snap ? 1.0F : 0.0F));
        }
    }

    private static int radius() {
        return SpicedCiderConfig.CLIENT_SPEC.isLoaded() ? SpicedCiderConfig.CLIENT.waywardLanternFogRadius.get() : 0;
    }

    static int pack(Vec3 camera, float partialTick) {
        if (zones.isEmpty()) return 0;
        List<Map.Entry<BlockPos, Zone>> nearest = new ArrayList<>(zones.entrySet());
        if (nearest.size() > MAX_ZONES) nearest.sort(Comparator.comparingDouble(entry -> entry.getKey().distToCenterSqr(camera)));
        int count = Math.min(MAX_ZONES, nearest.size());
        for (int i = 0; i < count; i++) {
            BlockPos pos = nearest.get(i).getKey();
            packed[i * 4] = (float) (pos.getX() + 0.5 - camera.x);
            packed[i * 4 + 1] = (float) (pos.getY() + 0.5 - camera.y);
            packed[i * 4 + 2] = (float) (pos.getZ() + 0.5 - camera.z);
            packed[i * 4 + 3] = Math.max(nearest.get(i).getValue().size(partialTick), 0.01F);
        }
        return count;
    }

    static float[] packed() {
        return packed;
    }

    public static float remaining(Vec3 position, float partialTick) {
        float remaining = 1.0F;
        for (Map.Entry<BlockPos, Zone> entry : zones.entrySet()) {
            BlockPos pos = entry.getKey();
            float size = Math.max(entry.getValue().size(partialTick), 0.01F);
            double x = pos.getX() + 0.5 - position.x;
            double y = (pos.getY() + 0.5 - position.y) * HEIGHT_SCALE;
            double z = pos.getZ() + 0.5 - position.z;
            float distance = (float) Math.sqrt(x * x + y * y + z * z);
            remaining *= (float) Mth.smoothstep(Mth.clamp((distance - size * INNER) / (size * (1.0F - INNER)), 0.0F, 1.0F));
        }
        return remaining;
    }

    private static final class Zone {
        private float previous;
        private float growth;
        private boolean present = true;

        private Zone(float growth) {
            this.previous = growth;
            this.growth = growth;
        }

        private float size(float partialTick) {
            return radius() * (float) Mth.smoothstep(Mth.lerp(partialTick, this.previous, this.growth));
        }
    }
}
