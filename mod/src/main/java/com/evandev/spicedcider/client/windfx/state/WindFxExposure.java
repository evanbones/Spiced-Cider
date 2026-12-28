package com.evandev.spicedcider.client.windfx.state;

import com.evandev.spicedcider.client.windfx.WindFx;
import com.evandev.spicedcider.client.windfx.foliage.FoliageProfile;
import com.evandev.spicedcider.client.windfx.foliage.FoliageProfiles;
import com.evandev.spicedcider.client.windfx.foliage.FoliageVertexData;
import com.evandev.spicedcider.wind.client.ClientWind;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.Vec3;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public final class WindFxExposure {
    public static final float MISS = 1.0F;
    public static final float LEAVES = 0.62F;
    public static final float INTERACTIVE = 0.82F;
    public static final float OCCLUDING = 0.02F;
    public static final float SOLID = 0.24F;
    public static final long LIFETIME_MS = 30000L;
    public static final int TICK_BUDGET = 384;
    public static final int WARM_BUDGET = 4096;
    public static final long WARM_MS = 3000L;
    public static final long WARM_NANOS = 4_000_000L;
    public static final int REFRESH_INSPECT = 4096;
    public static final int SWEEP_SECTIONS = 6;
    public static final int WARM_SECTIONS = 256;
    public static final long SWEEP_RESTART_MS = 30000L;
    public static final int SLICE_MARGIN = 2;
    public static final int REGION_MARGIN = 16;
    public static final int KEEP_SPREAD = 1;
    public static final int FALLBACK_SPREAD = 2;
    public static final int KEEP_MESHED_SPREAD = 4;
    public static final double JUMP_SQ = 64.0 * 64.0;

    private static final class Cell {
        volatile float value;
        float dirX;
        float dirZ;
        long computed;
        volatile boolean meshed;
    }

    private record Request(float dirX, float dirZ, float shown, boolean mesh) {
    }

    private record Result(ClientLevel level, long key, float value, float dirX, float dirZ, int range) {
    }

    private static final ConcurrentHashMap<Long, Cell> CELLS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Long, Request> PENDING = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Long, Integer> SECTION_WAIT = new ConcurrentHashMap<>();
    private static final ConcurrentLinkedQueue<Long> MESH_QUEUE = new ConcurrentLinkedQueue<>();
    private static final ConcurrentLinkedQueue<Long> OTHER_QUEUE = new ConcurrentLinkedQueue<>();
    private static final ConcurrentLinkedQueue<Result> RESULTS = new ConcurrentLinkedQueue<>();
    private static final ConcurrentLinkedQueue<Long> UNLOADED = new ConcurrentLinkedQueue<>();
    private static volatile boolean clearRequested;
    private static volatile int range = -1;
    private static volatile ClientLevel owner;

    private static final Long2ObjectOpenHashMap<LongOpenHashSet> BY_CHUNK = new Long2ObjectOpenHashMap<>();
    private static final LongOpenHashSet CHANGED = new LongOpenHashSet();
    private static final LongOpenHashSet DIRTY = new LongOpenHashSet();
    private static final LongOpenHashSet STALE = new LongOpenHashSet();
    private static final Long2IntOpenHashMap SWEPT = new Long2IntOpenHashMap();
    private static final LongArrayFIFOQueue EXPIRY_KEYS = new LongArrayFIFOQueue();
    private static final LongArrayFIFOQueue EXPIRY_TIMES = new LongArrayFIFOQueue();
    private static int keptBucket = -1;
    private static long warmUntil;
    private static long deadline = Long.MAX_VALUE;
    private static Vec3 lastCamera;
    private static int sweepRing;
    private static int sweepIndex;
    private static long sweepCentre = Long.MIN_VALUE;
    private static int sweepBucket = -1;
    private static long sweepStarted;

    public static float at(BlockAndTintGetter level, double x, double y, double z, float dirX, float dirZ) {
        return at(level, Mth.floor(x), Mth.floor(y), Mth.floor(z), dirX, dirZ);
    }

    public static float at(BlockAndTintGetter level, BlockPos pos, float dirX, float dirZ) {
        return at(level, pos.getX(), pos.getY(), pos.getZ(), dirX, dirZ);
    }

    public static float at(BlockAndTintGetter level, int x, int y, int z, float dirX, float dirZ) {
        if (level.getFluidState(new BlockPos(x, y, z)).is(FluidTags.WATER)) return 0.0F;
        if (!WindFx.config().windShelter()) return 1.0F;
        int r = ShelterRays.range(WindFx.config().windShelterRange());
        int bucket = ShelterRays.bucket(dirX, dirZ);
        int cx = x >> 1;
        int cy = y >> 1;
        int cz = z >> 1;
        long key = key(cx, cy, cz, bucket);
        boolean mesh = !(level instanceof Level);
        Cell cell = range == r ? CELLS.get(key) : null;
        if (cell != null) {
            if (mesh && !cell.meshed) cell.meshed = true;
            return cell.value;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.isSameThread() && minecraft.level != null) {
            adopt(minecraft.level, r);
            Cell stored = store(minecraft.level, key, r, dirX, dirZ, mesh);
            return stored != null ? stored.value : evaluate(minecraft.level, key, r, dirX, dirZ);
        }
        if (mesh) {
            int margin = level instanceof RenderChunkRegion ? REGION_MARGIN : SLICE_MARGIN;
            if (readable(x, y, z, cx, cz, dirX, dirZ, r, margin)) {
                float value = compute(level, 2 * cx + 1, 2 * cy + 1, 2 * cz + 1, dirX, dirZ, r);
                PENDING.computeIfPresent(key, (k, old) -> old.mesh ? new Request(old.dirX, old.dirZ, value, true) : old);
                ClientLevel tagged = owner;
                if (tagged != null) RESULTS.add(new Result(tagged, key, value, dirX, dirZ, r));
                return value;
            }
        }
        float shown = MISS;
        if (range == r) shown = nearestBucket(cx, cy, cz, bucket, MISS);
        register(key, dirX, dirZ, shown, mesh);
        return shown;
    }

    public static float compute(BlockAndTintGetter level, int ox, int oy, int oz, float dirX, float dirZ, int radius) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        Level chunked = level instanceof Level l ? l : null;
        return ShelterRays.shelter(new ShelterRays.Probe() {
            private ChunkAccess chunk;
            private int chunkX = Integer.MIN_VALUE;
            private int chunkZ = Integer.MIN_VALUE;

            @Override
            public float transmission(int x, int y, int z) {
                cursor.set(x, y, z);
                if (chunked == null) return WindFxExposure.transmission(level, cursor);
                int cx = x >> 4;
                int cz = z >> 4;
                if (cx != chunkX || cz != chunkZ) {
                    chunkX = cx;
                    chunkZ = cz;
                    chunk = chunked.getChunk(cx, cz, ChunkStatus.FULL, false);
                }
                if (chunk == null) return MISS;
                return WindFxExposure.transmission(level, cursor, chunk.getBlockState(cursor));
            }

            @Override
            public int sky(int x, int y, int z) {
                return level.getBrightness(LightLayer.SKY, cursor.set(x, y, z));
            }

            @Override
            public boolean hasSkyLight() {
                ClientLevel current = Minecraft.getInstance().level;
                return current == null || current.dimensionType().hasSkyLight();
            }
        }, ox, oy, oz, dirX, dirZ, radius);
    }

    public static float transmission(BlockAndTintGetter level, BlockPos pos) {
        return transmission(level, pos, level.getBlockState(pos));
    }

    public static float transmission(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        if (state.isAir() || state.getCollisionShape(level, pos).isEmpty()) return 1.0F;
        FoliageProfile profile = FoliageProfiles.get(state);
        if (profile != null) {
            if (profile.leaves()) return LEAVES;
            if (profile.plant() && profile.interactive()) return INTERACTIVE;
        }
        return state.canOcclude() ? OCCLUDING : SOLID;
    }

    public static void clear() {
        if (Minecraft.getInstance().isSameThread()) {
            clearNow();
        } else {
            clearRequested = true;
        }
    }

    public static void onBlockChanged(BlockPos pos) {
        if (CELLS.isEmpty() || range < 0 || !Minecraft.getInstance().isSameThread()) return;
        int reach = range + 2;
        int minX = pos.getX() - reach;
        int maxX = pos.getX() + reach;
        int minZ = pos.getZ() - reach;
        int maxZ = pos.getZ() + reach;
        int top = pos.getY() + 2;
        int bottom = pos.getY() - 2;
        SWEPT.remove(SectionPos.asLong(pos));
        for (int chunkX = minX >> 4; chunkX <= maxX >> 4; chunkX++) {
            for (int chunkZ = minZ >> 4; chunkZ <= maxZ >> 4; chunkZ++) {
                LongOpenHashSet keys = BY_CHUNK.get(ChunkPos.asLong(chunkX, chunkZ));
                if (keys == null) continue;
                keys.forEach(key -> {
                    int bx = (int) (key >> 39) << 1;
                    int bz = (int) (key << 25 >> 39) << 1;
                    int by = (int) (key << 50 >> 54) << 1;
                    if (bx + 1 >= minX && bx <= maxX && bz + 1 >= minZ && bz <= maxZ && by <= top && (by + 1 >= bottom || sameColumn(bx, bz, pos))) {
                        STALE.add(key);
                    }
                });
            }
        }
    }

    private static boolean sameColumn(int bx, int bz, BlockPos pos) {
        return Math.abs(bx - pos.getX()) <= 1 && Math.abs(bz - pos.getZ()) <= 1;
    }

    public static void onChunkUnloaded(ChunkPos chunk) {
        UNLOADED.add(chunk.toLong());
    }

    public static void tick(Minecraft minecraft) {
        if (clearRequested) clearNow();
        ClientLevel level = minecraft.level;
        if (level == null || !WindFx.config().windShelter()) {
            if (owner != null || !CELLS.isEmpty()) clearNow();
            owner = null;
            return;
        }
        int r = ShelterRays.range(WindFx.config().windShelterRange());
        adopt(level, r);
        long now = Util.getMillis();
        Vec3 camera = minecraft.gameRenderer.getMainCamera().getPosition();
        if (lastCamera == null || lastCamera.distanceToSqr(camera) > JUMP_SQ) warmUntil = now + WARM_MS;
        lastCamera = camera;
        boolean warm = now < warmUntil;
        deadline = warm ? System.nanoTime() + WARM_NANOS : Long.MAX_VALUE;
        float liveX = ClientWind.active() ? ClientWind.directionX() : WindFx.state().directionX();
        float liveZ = ClientWind.active() ? ClientWind.directionZ() : WindFx.state().directionZ();
        int liveBucket = ShelterRays.bucket(liveX, liveZ);
        dropUnloaded();
        if (liveBucket != keptBucket) rebucket(liveBucket);
        acceptResults(level, r, now);
        int budget = drain(level, r, MESH_QUEUE, warm ? WARM_BUDGET : TICK_BUDGET);
        budget = drain(level, r, OTHER_QUEUE, budget);
        budget = refresh(level, r, now, liveX, liveZ, liveBucket, budget);
        if (budget > 0 && (WindFx.foliageEnabled() || WindFx.lanternsEnabled())) sweep(minecraft, level, r, now, liveX, liveZ, liveBucket, budget, warm ? WARM_SECTIONS : SWEEP_SECTIONS);
        deadline = Long.MAX_VALUE;
        for (long section : DIRTY) {
            minecraft.levelRenderer.setSectionDirty(SectionPos.x(section), SectionPos.y(section), SectionPos.z(section));
        }
        DIRTY.clear();
    }

    private static void clearNow() {
        clearRequested = false;
        MESH_QUEUE.clear();
        OTHER_QUEUE.clear();
        RESULTS.clear();
        PENDING.clear();
        SECTION_WAIT.clear();
        CELLS.clear();
        BY_CHUNK.clear();
        CHANGED.clear();
        DIRTY.clear();
        STALE.clear();
        SWEPT.clear();
        EXPIRY_KEYS.clear();
        EXPIRY_TIMES.clear();
        keptBucket = -1;
        sweepCentre = Long.MIN_VALUE;
    }

    private static void adopt(ClientLevel level, int r) {
        if (level != owner || r != range) {
            clearNow();
            owner = level;
            range = r;
            warmUntil = Util.getMillis() + WARM_MS;
        }
    }

    private static void register(long key, float dirX, float dirZ, float shown, boolean mesh) {
        boolean[] queue = {false};
        PENDING.compute(key, (k, old) -> {
            if (old == null || (mesh && !old.mesh)) {
                if (mesh) SECTION_WAIT.merge(section(k), 1, Integer::sum);
                queue[0] = true;
                return old == null ? new Request(dirX, dirZ, shown, mesh) : new Request(old.dirX, old.dirZ, shown, true);
            }
            return mesh ? new Request(old.dirX, old.dirZ, shown, true) : old;
        });
        if (queue[0]) (mesh ? MESH_QUEUE : OTHER_QUEUE).add(key);
    }

    private static int drain(ClientLevel level, int r, ConcurrentLinkedQueue<Long> queue, int budget) {
        Long key;
        while (budget > 0 && System.nanoTime() < deadline && (key = queue.poll()) != null) {
            Request request = PENDING.remove(key);
            if (request == null) continue;
            Cell cell = store(level, key, r, request.dirX, request.dirZ, request.mesh);
            budget--;
            if (!request.mesh) continue;
            long section = section(key);
            if (cell != null && differs(request.shown, cell.value)) CHANGED.add(section);
            Integer left = SECTION_WAIT.computeIfPresent(section, (k, count) -> count > 1 ? count - 1 : null);
            if (left == null && CHANGED.remove(section)) DIRTY.add(section);
        }
        return budget;
    }

    private static void acceptResults(ClientLevel level, int r, long now) {
        Result result;
        while ((result = RESULTS.poll()) != null) {
            if (result.level != level || result.range != r || !loaded(level, result.key)) continue;
            Cell cell = CELLS.get(result.key);
            if (cell == null) {
                cell = new Cell();
                insert(result.key, cell);
            }
            cell.dirX = result.dirX;
            cell.dirZ = result.dirZ;
            cell.value = result.value;
            stamp(result.key, cell, now);
            cell.meshed = true;
        }
    }

    private static int refresh(ClientLevel level, int r, long now, float liveX, float liveZ, int liveBucket, int budget) {
        if (!STALE.isEmpty()) {
            LongIterator stale = STALE.iterator();
            while (budget > 0 && stale.hasNext() && System.nanoTime() < deadline) {
                long key = stale.nextLong();
                stale.remove();
                Cell cell = CELLS.get(key);
                if (cell == null) continue;
                if (!loaded(level, key)) {
                    CELLS.remove(key);
                    unindex(key);
                    continue;
                }
                reevaluate(level, key, cell, r, now, liveX, liveZ, liveBucket);
                budget--;
            }
        }
        for (int seen = 0; budget > 0 && seen < REFRESH_INSPECT && !EXPIRY_KEYS.isEmpty() && System.nanoTime() < deadline; seen++) {
            long stamped = EXPIRY_TIMES.firstLong();
            if (now - stamped < LIFETIME_MS) break;
            long key = EXPIRY_KEYS.dequeueLong();
            EXPIRY_TIMES.dequeueLong();
            Cell cell = CELLS.get(key);
            if (cell == null || cell.computed != stamped) continue;
            if (!loaded(level, key)) {
                CELLS.remove(key);
                unindex(key);
                continue;
            }
            reevaluate(level, key, cell, r, now, liveX, liveZ, liveBucket);
            budget--;
        }
        return budget;
    }

    private static void reevaluate(ClientLevel level, long key, Cell cell, int r, long now, float liveX, float liveZ, int liveBucket) {
        if ((key & 0xF) == liveBucket) {
            cell.dirX = liveX;
            cell.dirZ = liveZ;
        }
        float before = cell.value;
        cell.value = evaluate(level, key, r, cell.dirX, cell.dirZ);
        stamp(key, cell, now);
        if (cell.meshed && differs(before, cell.value)) dirty(key);
    }

    private static void stamp(long key, Cell cell, long now) {
        cell.computed = now;
        EXPIRY_KEYS.enqueue(key);
        EXPIRY_TIMES.enqueue(now);
    }

    private static void rebucket(int liveBucket) {
        keptBucket = liveBucket;
        Iterator<Map.Entry<Long, Cell>> it = CELLS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Long, Cell> entry = it.next();
            int spread = bucketDistance((int) (entry.getKey() & 0xF), liveBucket);
            if (spread > (entry.getValue().meshed ? KEEP_MESHED_SPREAD : KEEP_SPREAD)) {
                it.remove();
                unindex(entry.getKey());
            }
        }
    }

    private static void dropUnloaded() {
        Long chunk;
        while ((chunk = UNLOADED.poll()) != null) {
            int chunkX = ChunkPos.getX(chunk);
            int chunkZ = ChunkPos.getZ(chunk);
            SWEPT.keySet().removeIf((long section) -> SectionPos.x(section) == chunkX && SectionPos.z(section) == chunkZ);
            LongOpenHashSet keys = BY_CHUNK.remove((long) chunk);
            if (keys != null) keys.forEach(key -> CELLS.remove(key));
        }
    }

    private static Cell store(ClientLevel level, long key, int r, float dirX, float dirZ, boolean mesh) {
        if (!loaded(level, key)) return null;
        float value = evaluate(level, key, r, dirX, dirZ);
        Cell cell = CELLS.get(key);
        if (cell == null) {
            cell = new Cell();
            cell.value = value;
            insert(key, cell);
        } else {
            float before = cell.value;
            cell.value = value;
            if (cell.meshed && differs(before, value)) dirty(key);
        }
        cell.dirX = dirX;
        cell.dirZ = dirZ;
        stamp(key, cell, Util.getMillis());
        if (mesh) cell.meshed = true;
        return cell;
    }

    private static void insert(long key, Cell cell) {
        CELLS.put(key, cell);
        int bx = (int) (key >> 39) << 1;
        int bz = (int) (key << 25 >> 39) << 1;
        BY_CHUNK.computeIfAbsent(ChunkPos.asLong(bx >> 4, bz >> 4), k -> new LongOpenHashSet()).add(key);
    }

    private static void unindex(long key) {
        int bx = (int) (key >> 39) << 1;
        int bz = (int) (key << 25 >> 39) << 1;
        long chunk = ChunkPos.asLong(bx >> 4, bz >> 4);
        LongOpenHashSet keys = BY_CHUNK.get(chunk);
        if (keys != null && keys.remove(key) && keys.isEmpty()) BY_CHUNK.remove(chunk);
    }

    private static void dirty(long key) {
        long section = section(key);
        if (SECTION_WAIT.containsKey(section)) {
            CHANGED.add(section);
        } else {
            DIRTY.add(section);
        }
    }

    private static float nearestBucket(int cx, int cy, int cz, int bucket, float fallback) {
        for (int step = 1; step <= FALLBACK_SPREAD; step++) {
            Cell near = CELLS.get(key(cx, cy, cz, Math.floorMod(bucket + step, ShelterRays.BUCKETS)));
            if (near == null) near = CELLS.get(key(cx, cy, cz, Math.floorMod(bucket - step, ShelterRays.BUCKETS)));
            if (near != null) return near.value;
        }
        return fallback;
    }

    private static boolean readable(int x, int y, int z, int cx, int cz, float dirX, float dirZ, int r, int margin) {
        int minX = SectionPos.sectionToBlockCoord(SectionPos.blockToSectionCoord(x)) - margin;
        int minZ = SectionPos.sectionToBlockCoord(SectionPos.blockToSectionCoord(z)) - margin;
        int[] box = ShelterRays.footprint(2 * cx + 1, 2 * cz + 1, dirX, dirZ, r);
        return box[0] >= minX && box[1] >= minZ && box[2] <= minX + 15 + 2 * margin && box[3] <= minZ + 15 + 2 * margin;
    }

    private static void sweep(Minecraft minecraft, ClientLevel level, int r, long now, float dx, float dz, int bucket, int budget, int sectionLimit) {
        BlockPos eye = minecraft.gameRenderer.getMainCamera().getBlockPosition();
        int ccx = eye.getX() >> 4;
        int ccz = eye.getZ() >> 4;
        long centre = ChunkPos.asLong(ccx, ccz);
        if (centre != sweepCentre || bucket != sweepBucket || now - sweepStarted > SWEEP_RESTART_MS) {
            sweepCentre = centre;
            sweepBucket = bucket;
            sweepStarted = now;
            sweepRing = 0;
            sweepIndex = 0;
        }
        int maxRing = minecraft.options.getEffectiveRenderDistance() + 1;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int scanned = 0;
        while (budget > 0 && scanned < sectionLimit && sweepRing <= maxRing && System.nanoTime() < deadline) {
            int perimeter = sweepRing == 0 ? 1 : sweepRing * 8;
            if (sweepIndex >= perimeter) {
                sweepRing++;
                sweepIndex = 0;
                continue;
            }
            int[] offset = ringOffset(sweepRing, sweepIndex);
            int chunkX = ccx + offset[0];
            int chunkZ = ccz + offset[1];
            LevelChunk chunk = level.getChunkSource().getChunk(chunkX, chunkZ, false);
            if (chunk == null) {
                sweepIndex++;
                continue;
            }
            LevelChunkSection[] sections = chunk.getSections();
            for (int i = 0; i < sections.length && budget > 0 && System.nanoTime() < deadline; i++) {
                LevelChunkSection section = sections[i];
                if (section.hasOnlyAir() || !section.maybeHas(WindFxExposure::wanted)) continue;
                int sectionY = level.getSectionYFromSectionIndex(i);
                long sectionKey = SectionPos.asLong(chunkX, sectionY, chunkZ);
                if (SWEPT.get(sectionKey) == bucket + 1) continue;
                scanned++;
                int baseY = SectionPos.sectionToBlockCoord(sectionY);
                int index = 0;
                for (; index < 4096 && budget > 0; index++) {
                    int lx = index & 15;
                    int lz = (index >> 4) & 15;
                    int ly = index >> 8;
                    if (!wanted(section.getBlockState(lx, ly, lz))) continue;
                    int x = (chunkX << 4) + lx;
                    int y = baseY + ly;
                    int z = (chunkZ << 4) + lz;
                    long key = key(x >> 1, y >> 1, z >> 1, bucket);
                    if (CELLS.containsKey(key) || level.getFluidState(cursor.set(x, y, z)).is(FluidTags.WATER)) continue;
                    Cell cell = new Cell();
                    cell.value = evaluate(level, key, r, dx, dz);
                    cell.dirX = dx;
                    cell.dirZ = dz;
                    insert(key, cell);
                    stamp(key, cell, now);
                    budget--;
                }
                if (index == 4096) SWEPT.put(sectionKey, bucket + 1);
            }
            if (budget > 0 && System.nanoTime() < deadline) sweepIndex++;
        }
    }

    private static boolean wanted(BlockState state) {
        return state.getBlock() instanceof LanternBlock || FoliageProfiles.get(state) != null;
    }

    private static int[] ringOffset(int ring, int index) {
        if (ring == 0) return new int[]{0, 0};
        int side = ring * 2;
        int along = index % side;
        return switch (index / side) {
            case 0 -> new int[]{-ring + along, -ring};
            case 1 -> new int[]{ring, -ring + along};
            case 2 -> new int[]{ring - along, ring};
            default -> new int[]{-ring, ring - along};
        };
    }

    private static int bucketDistance(int a, int b) {
        int d = Math.floorMod(a - b, ShelterRays.BUCKETS);
        return Math.min(d, ShelterRays.BUCKETS - d);
    }

    private static boolean loaded(ClientLevel level, long key) {
        int bx = (int) (key >> 39) << 1;
        int bz = (int) (key << 25 >> 39) << 1;
        return level.hasChunk(bx >> 4, bz >> 4);
    }

    private static float evaluate(ClientLevel level, long key, int r, float dx, float dz) {
        int cy = (int) (key << 50 >> 54);
        int cz = (int) (key << 25 >> 39);
        int cx = (int) (key >> 39);
        return compute(level, 2 * cx + 1, 2 * cy + 1, 2 * cz + 1, dx, dz, r);
    }

    private static long section(long key) {
        int cy = (int) (key << 50 >> 54);
        int cz = (int) (key << 25 >> 39);
        int cx = (int) (key >> 39);
        return SectionPos.asLong((cx << 1) >> 4, (cy << 1) >> 4, (cz << 1) >> 4);
    }

    private static long key(int cx, int cy, int cz, int bucket) {
        return ((long) cx << 39) | (((long) cz & 0x1FFFFFFL) << 14) | (((long) cy & 0x3FFL) << 4) | (bucket & 0xF);
    }

    private static boolean differs(float a, float b) {
        return FoliageVertexData.quantizeExposure(a) != FoliageVertexData.quantizeExposure(b);
    }
}
