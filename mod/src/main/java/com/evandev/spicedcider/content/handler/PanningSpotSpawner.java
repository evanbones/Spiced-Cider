package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.content.item.PanItem;
import com.evandev.spicedcider.entities.panning.PanningSpot;
import com.evandev.spicedcider.registry.ModEntityTypes;
import com.evandev.spicedcider.registry.ModTags;
import com.evandev.spicedcider.util.CarriedItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.HashSet;
import java.util.Set;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class PanningSpotSpawner {
    private static final int INTERVAL = 20;
    private static final float CHUNK_CHANCE = 0.006F;
    private static final int MAX_NEARBY = 8;
    private static final double NEARBY_RADIUS = 32.0;
    private static final int CANDIDATES = 8;
    private static final int MAX_DEPTH = 3;
    private static final int SPACING = 2;
    private static final int MIN_WATER = 7;

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % INTERVAL != 0) return;
        if (level.players().isEmpty() || !SpicedCiderConfig.feature("panning")) return;
        RandomSource random = level.random;
        Set<Long> visited = new HashSet<>();
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator() || !CarriedItems.has(player, stack -> stack.getItem() instanceof PanItem)) continue;
            AABB area = player.getBoundingBox().inflate(NEARBY_RADIUS, level.getHeight(), NEARBY_RADIUS);
            if (level.getEntitiesOfClass(PanningSpot.class, area).size() >= MAX_NEARBY) continue;
            ChunkPos center = player.chunkPosition();
            for (int cx = center.x - 1; cx <= center.x + 1; cx++) {
                for (int cz = center.z - 1; cz <= center.z + 1; cz++) {
                    if (!visited.add(ChunkPos.asLong(cx, cz)) || random.nextFloat() >= CHUNK_CHANCE) continue;
                    if (level.getChunkSource().getChunkNow(cx, cz) == null) continue;
                    trySpawn(level, new ChunkPos(cx, cz), random);
                }
            }
        }
    }

    private static void trySpawn(ServerLevel level, ChunkPos chunk, RandomSource random) {
        for (int i = 0; i < CANDIDATES; i++) {
            int x = chunk.getMinBlockX() + random.nextInt(16);
            int z = chunk.getMinBlockZ() + random.nextInt(16);
            BlockPos surface = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
            if (canSpawn(level, surface)) {
                PanningSpot spot = ModEntityTypes.PANNING_SPOT.get().create(level);
                if (spot == null) return;
                spot.moveTo(x + 0.5, surface.getY() + 1, z + 0.5, 0.0F, 0.0F);
                level.addFreshEntity(spot);
                return;
            }
        }
    }

    private static boolean canSpawn(ServerLevel level, BlockPos surface) {
        if (!PanningSpot.isOpenWater(level, surface)) return false;
        BlockPos.MutableBlockPos floor = surface.mutable();
        int depth = 0;
        while (level.getFluidState(floor).isSourceOfType(Fluids.WATER)) {
            if (++depth > MAX_DEPTH) return false;
            floor.move(0, -1, 0);
        }
        if (!level.getBlockState(floor).is(ModTags.Blocks.PANNING_SPOT_FLOOR)) return false;
        AABB around = new AABB(surface).inflate(SPACING, 1, SPACING);
        if (!level.getEntitiesOfClass(PanningSpot.class, around).isEmpty()) return false;
        int water = 0;
        for (int dx = -SPACING; dx <= SPACING; dx++) {
            for (int dz = -SPACING; dz <= SPACING; dz++) {
                if (PanningSpot.isOpenWater(level, surface.offset(dx, 0, dz))) water++;
            }
        }
        return water >= MIN_WATER;
    }
}
