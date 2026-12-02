package com.evandev.spicedcider.client.abyss;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.block.VentBlock;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;

import java.lang.ref.WeakReference;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class DistantVentSmoke {
    private static final double NEAR_START = 10.0;
    private static final double NEAR_FULL = 22.0;
    private static final double MAX_RANGE = 96.0;
    private static final float CHANCE = 1.0F / 12.0F;
    private static final int MAX_PUFFS_PER_TICK = 12;

    private static final Long2ObjectOpenHashMap<long[]> VENTS = new Long2ObjectOpenHashMap<>();
    private static final RandomSource RANDOM = RandomSource.create();
    private static long[] flat = new long[0];
    private static boolean dirty;
    private static int cursor;
    private static WeakReference<ClientLevel> trackedLevel = new WeakReference<>(null);

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ClientLevel level)) return;
        syncLevel(level);
        ChunkAccess chunk = event.getChunk();
        long key = chunk.getPos().toLong();
        LongArrayList found = null;
        LevelChunkSection[] sections = chunk.getSections();
        BlockPos.MutableBlockPos above = new BlockPos.MutableBlockPos();
        for (int index = 0; index < sections.length; index++) {
            LevelChunkSection section = sections[index];
            if (section.hasOnlyAir() || !section.maybeHas(state -> state.getBlock() instanceof VentBlock)) continue;
            int baseX = chunk.getPos().getMinBlockX();
            int baseY = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(index));
            int baseZ = chunk.getPos().getMinBlockZ();
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        BlockState state = section.getBlockState(x, y, z);
                        if (!isVentTop(state)) continue;
                        above.set(baseX + x, baseY + y + 1, baseZ + z);
                        if (chunk.getBlockState(above).getBlock() instanceof VentBlock) continue;
                        if (found == null) found = new LongArrayList();
                        found.add(BlockPos.asLong(baseX + x, baseY + y, baseZ + z));
                    }
                }
            }
        }
        if (found != null) {
            VENTS.put(key, found.toLongArray());
            dirty = true;
        } else if (VENTS.remove(key) != null) {
            dirty = true;
        }
    }

    @SubscribeEvent
    public static void onChunkUnload(ChunkEvent.Unload event) {
        if (!(event.getLevel() instanceof ClientLevel)) return;
        if (VENTS.remove(event.getChunk().getPos().toLong()) != null) dirty = true;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.isPaused() || minecraft.player == null) return;
        syncLevel(level);
        if (VENTS.isEmpty()) return;
        ParticleStatus status = minecraft.options.particles().get();
        if (status == ParticleStatus.MINIMAL) return;
        if (dirty) rebuild();
        if (flat.length == 0) return;

        Vec3 center = minecraft.player.position();
        float chance = status == ParticleStatus.DECREASED ? CHANCE * 0.5F : CHANCE;
        int budget = MAX_PUFFS_PER_TICK;
        int count = flat.length;
        cursor = cursor % count;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < count && budget > 0; i++) {
            int index = (cursor + i) % count;
            long packed = flat[index];
            pos.set(BlockPos.getX(packed), BlockPos.getY(packed), BlockPos.getZ(packed));
            double distance = Math.sqrt(center.distanceToSqr(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5));
            if (distance > MAX_RANGE || distance < NEAR_START) continue;
            float fade = (float) Math.min(1.0, (distance - NEAR_START) / (NEAR_FULL - NEAR_START));
            if (RANDOM.nextFloat() >= chance * fade) continue;
            BlockState state = level.getBlockState(pos);
            if (!isVentTop(state) || level.getBlockState(pos.above()).getBlock() instanceof VentBlock) {
                VENTS.computeIfPresent(ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4), (key, vents) -> without(vents, packed));
                dirty = true;
                continue;
            }
            budget -= spawn(level, pos, state, (VentBlock) state.getBlock());
        }
        cursor = (cursor + 1 + RANDOM.nextInt(Math.max(count, 1))) % count;
    }

    private static int spawn(ClientLevel level, BlockPos pos, BlockState state, VentBlock vent) {
        boolean waterlogged = state.getValue(VentBlock.WATERLOGGED);
        int puffs = waterlogged ? 2 : 1;
        for (int i = 0; i < puffs; i++) {
            double x = pos.getX() + 0.5 + (RANDOM.nextDouble() - 0.5) * 0.35;
            double z = pos.getZ() + 0.5 + (RANDOM.nextDouble() - 0.5) * 0.35;
            double y = pos.getY() + 0.9 + RANDOM.nextDouble() * 0.3;
            level.addAlwaysVisibleParticle(vent.smoke(), true, x, y, z, (RANDOM.nextDouble() - 0.5) * 0.01, RANDOM.nextDouble() * 0.02, (RANDOM.nextDouble() - 0.5) * 0.01);
        }
        return puffs;
    }

    private static boolean isVentTop(BlockState state) {
        return state.getBlock() instanceof VentBlock && state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y;
    }

    private static long[] without(long[] vents, long packed) {
        LongArrayList kept = new LongArrayList(vents.length);
        for (long vent : vents) if (vent != packed) kept.add(vent);
        return kept.isEmpty() ? null : kept.toLongArray();
    }

    private static void rebuild() {
        LongArrayList all = new LongArrayList();
        for (long[] vents : VENTS.values()) all.addElements(all.size(), vents);
        flat = all.toLongArray();
        dirty = false;
    }

    private static void syncLevel(ClientLevel level) {
        if (trackedLevel.get() == level) return;
        trackedLevel = new WeakReference<>(level);
        VENTS.clear();
        flat = new long[0];
        dirty = false;
        cursor = 0;
    }
}
