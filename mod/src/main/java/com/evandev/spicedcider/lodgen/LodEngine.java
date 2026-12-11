package com.evandev.spicedcider.lodgen;

import com.evandev.spicedcider.SpicedCider;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.Supplier;

final class LodEngine implements LodDimension.Scheduler {
    private static final int TILE = 8;
    private static final long NONE = Long.MIN_VALUE;
    private static final long MAX_TICK_NANOS = 45_000_000L;
    private static final long STATS_INTERVAL_MS = 5_000L;
    private static final long CURSOR_LIFETIME_MS = 30_000L;
    private static final int PREVIEW_FINE_CHUNKS = 16;
    private static final int PREVIEW_MEDIUM_CHUNKS = 40;

    final LodDelivery delivery = new LodDelivery();
    private final MinecraftServer server;
    private final int threads;
    private final int maxBacklog;
    private final ExecutorService pool;
    private final ExecutorService previewPool;
    private final int previewThreads;
    private final Thread coordinator;
    private final BlockingQueue<Runnable> events = new LinkedBlockingQueue<>();
    private final Map<ResourceKey<Level>, LodDimension> dimensions = new HashMap<>();
    private final Map<ResourceKey<Level>, LongSet> abandoned = new HashMap<>();
    private final Map<UUID, Cursor> cursors = new HashMap<>();
    private final Map<UUID, Cursor> previewCursors = new HashMap<>();
    private final Map<ResourceKey<Level>, LongSet> previewing = new HashMap<>();
    private final Map<ResourceKey<Level>, LongSet> previewFailed = new HashMap<>();
    private final Queue<UUID> resets = new ConcurrentLinkedQueue<>();
    private final Map<UUID, Integer> remaining = new ConcurrentHashMap<>();
    private final AtomicLong completed = new AtomicLong();
    private volatile List<LodTarget> targets = List.of();
    private volatile boolean running = true;
    private volatile double rate;
    private int busy;
    private int previewBusy;
    private int previewRotation;
    private int previewWarnings;
    private long statsTime;
    private long statsCompleted;
    private int rotation;

    LodEngine(MinecraftServer server, int threads) {
        this.server = server;
        this.threads = threads;
        this.maxBacklog = threads / 2 + 2;
        this.pool = Executors.newFixedThreadPool(threads, LodThreads.factory("Spiced Cider LoD worker"));
        this.previewThreads = Mth.clamp(Runtime.getRuntime().availableProcessors() / 4, threads, 8);
        this.previewPool = Executors.newFixedThreadPool(previewThreads, LodThreads.factory("Spiced Cider LoD preview"));
        this.coordinator = LodThreads.create(this::loop, "Spiced Cider LoD coordinator");
        this.coordinator.start();
    }

    void update(List<LodTarget> next) {
        targets = List.copyOf(next);
    }

    void reset(UUID player) {
        resets.add(player);
    }

    int remaining(UUID player) {
        return remaining.getOrDefault(player, -1);
    }

    double rate() {
        return rate;
    }

    long completed() {
        return completed.get();
    }

    void stop() {
        running = false;
        coordinator.interrupt();
        pool.shutdownNow();
        previewPool.shutdownNow();
        try {
            coordinator.join(10_000L);
            pool.awaitTermination(5, TimeUnit.SECONDS);
            previewPool.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
        if (!coordinator.isAlive()) {
            dimensions.values().forEach(LodDimension::clear);
            dimensions.clear();
        }
        events.clear();
        delivery.clear(server);
        targets = List.of();
    }

    @Override
    public boolean hasCapacity() {
        return busy < threads;
    }

    @Override
    public <T> void submit(Supplier<T> work, Consumer<T> done) {
        busy++;
        try {
            pool.execute(() -> {
                T result = null;
                try {
                    result = work.get();
                } finally {
                    T finished = result;
                    events.add(() -> {
                        busy--;
                        done.accept(finished);
                    });
                }
            });
        } catch (RejectedExecutionException exception) {
            busy--;
        }
    }

    private void loop() {
        while (running) {
            try {
                UUID reset;
                while ((reset = resets.poll()) != null) {
                    cursors.remove(reset);
                    previewCursors.remove(reset);
                }
                Runnable event;
                while ((event = events.poll()) != null) event.run();

                List<LodTarget> snapshot = targets;
                dropIdleDimensions(snapshot);
                updateStats(snapshot);
                boolean planning = !snapshot.isEmpty() && LodGen.enabled() && server.getAverageTickTimeNanos() <= MAX_TICK_NANOS;
                if (planning && LodGen.previewEnabled()) planPreviews(snapshot);
                if (planning) planTiles(snapshot);
                for (LodDimension dimension : dimensions.values()) dimension.dispatch();

                event = events.poll(busy > 0 || previewBusy > 0 ? 100L : 250L, TimeUnit.MILLISECONDS);
                if (event != null) event.run();
            } catch (InterruptedException exception) {
                break;
            } catch (Throwable throwable) {
                SpicedCider.LOGGER.error("LoD generation loop failed", throwable);
                try {
                    Thread.sleep(1000L);
                } catch (InterruptedException exception) {
                    break;
                }
            }
        }
    }

    private void planTiles(List<LodTarget> snapshot) {
        int attempts = snapshot.size();
        while (backlog() < maxBacklog && attempts > 0) {
            LodTarget target = snapshot.get(Math.floorMod(rotation++, snapshot.size()));
            if (!delivery.accepting(target)) {
                attempts--;
                continue;
            }
            long seed = nextSeed(target);
            if (seed == NONE) {
                attempts--;
                continue;
            }
            planTile(target.level(), Math.floorDiv(ChunkPos.getX(seed), TILE), Math.floorDiv(ChunkPos.getZ(seed), TILE), snapshot);
        }
    }

    private void planPreviews(List<LodTarget> snapshot) {
        int attempts = snapshot.size();
        while (previewBusy < previewThreads && attempts > 0) {
            LodTarget target = snapshot.get(Math.floorMod(previewRotation++, snapshot.size()));
            if (!LodPreview.supports(target.level()) || !delivery.accepting(target)) {
                attempts--;
                continue;
            }
            ServerLevel level = target.level();
            LodDimension dimension = dimension(level);
            LongSet running = previewing.computeIfAbsent(level.dimension(), key -> new LongOpenHashSet());
            LongSet failed = previewFailed.computeIfAbsent(level.dimension(), key -> new LongOpenHashSet());
            long pos = scan(previewCursors, target, (x, z) -> {
                long candidate = ChunkPos.asLong(x, z);
                return target.missing(x, z) && !running.contains(candidate) && !failed.contains(candidate);
            });
            if (pos == NONE) {
                attempts--;
                continue;
            }
            int x = ChunkPos.getX(pos);
            int z = ChunkPos.getZ(pos);
            int distance = Math.max(Math.abs(x - target.chunkX()), Math.abs(z - target.chunkZ()));
            int size = distance < PREVIEW_FINE_CHUNKS ? LodPreview.FINE : distance < PREVIEW_MEDIUM_CHUNKS ? LodPreview.MEDIUM : LodPreview.COARSE;
            running.add(pos);
            previewBusy++;
            try {
                previewPool.execute(() -> {
                    LodColumn column = null;
                    try {
                        column = LodPreview.build(level, dimension.biomes(), x, z, size);
                    } catch (Throwable throwable) {
                        if (previewWarnings++ < 10) SpicedCider.LOGGER.warn("LoD preview failed for chunk {}, {}", x, z, throwable);
                    } finally {
                        LodColumn built = column;
                        events.add(() -> {
                            previewBusy--;
                            running.remove(pos);
                            if (built == null) {
                                failed.add(pos);
                            } else {
                                deliverPreview(level, built);
                            }
                        });
                    }
                });
            } catch (RejectedExecutionException exception) {
                previewBusy--;
                running.remove(pos);
                return;
            }
        }
    }

    private void deliverPreview(ServerLevel level, LodColumn column) {
        List<LodTarget> recipients = new ArrayList<>();
        for (LodTarget target : targets) {
            if (target.level() == level && target.missing(column.x(), column.z())) recipients.add(target);
        }
        if (!recipients.isEmpty()) delivery.deliver(level, column, recipients, true);
    }

    private int backlog() {
        int total = 0;
        for (LodDimension dimension : dimensions.values()) total += dimension.backlog();
        return total;
    }

    private void planTile(ServerLevel level, int tileX, int tileZ, List<LodTarget> snapshot) {
        LodDimension dimension = dimension(level);
        LongSet skip = abandoned.computeIfAbsent(level.dimension(), key -> new LongOpenHashSet());
        LongSet wanted = new LongOpenHashSet();
        for (int z = tileZ * TILE; z < tileZ * TILE + TILE; z++) {
            for (int x = tileX * TILE; x < tileX * TILE + TILE; x++) {
                long pos = ChunkPos.asLong(x, z);
                if (skip.contains(pos) || dimension.pending(pos)) continue;
                for (LodTarget target : snapshot) {
                    if (target.level() == level && target.wants(x, z)) {
                        wanted.add(pos);
                        break;
                    }
                }
            }
        }
        if (!wanted.isEmpty()) dimension.request(wanted, tileX * TILE + TILE / 2, tileZ * TILE + TILE / 2);
    }

    private LodDimension dimension(ServerLevel level) {
        return dimensions.computeIfAbsent(level.dimension(), key -> new LodDimension(level, this,
                column -> deliver(level, column),
                pos -> abandoned.computeIfAbsent(key, k -> new LongOpenHashSet()).add(pos)));
    }

    private void deliver(ServerLevel level, LodColumn column) {
        List<LodTarget> recipients = new ArrayList<>();
        for (LodTarget target : targets) {
            if (target.level() == level && target.wants(column.x(), column.z())) recipients.add(target);
        }
        if (recipients.isEmpty()) return;
        delivery.deliver(level, column, recipients, false);
        completed.incrementAndGet();
    }

    private long nextSeed(LodTarget target) {
        LongSet skip = abandoned.getOrDefault(target.level().dimension(), LongSet.of());
        LodDimension dimension = dimensions.get(target.level().dimension());
        return scan(cursors, target, (x, z) -> check(target, skip, dimension, x, z) != NONE);
    }

    private static long scan(Map<UUID, Cursor> cursors, LodTarget target, Candidate candidate) {
        Cursor cursor = cursors.get(target.player());
        if (cursor == null || cursor.level != target.level().dimension() || cursor.x != target.chunkX() || cursor.z != target.chunkZ()
                || cursor.radius != target.radius() || System.currentTimeMillis() - cursor.created > CURSOR_LIFETIME_MS) {
            cursor = new Cursor(target.level().dimension(), target.chunkX(), target.chunkZ(), target.radius());
            cursors.put(target.player(), cursor);
        }
        for (; cursor.ring <= target.radius(); cursor.ring++) {
            int ring = cursor.ring;
            for (int i = -ring; i <= ring; i++) {
                int x = target.chunkX() + i;
                int z = target.chunkZ() - ring;
                if (candidate.test(x, z)) return ChunkPos.asLong(x, z);
                z = target.chunkZ() + ring;
                if (candidate.test(x, z)) return ChunkPos.asLong(x, z);
                if (i == -ring || i == ring) continue;
                x = target.chunkX() - ring;
                z = target.chunkZ() + i;
                if (candidate.test(x, z)) return ChunkPos.asLong(x, z);
                x = target.chunkX() + ring;
                if (candidate.test(x, z)) return ChunkPos.asLong(x, z);
            }
        }
        return NONE;
    }

    private interface Candidate {
        boolean test(int x, int z);
    }

    private static long check(LodTarget target, LongSet skip, LodDimension dimension, int x, int z) {
        if (!target.wants(x, z)) return NONE;
        long pos = ChunkPos.asLong(x, z);
        return skip.contains(pos) || (dimension != null && dimension.pending(pos)) ? NONE : pos;
    }

    private void updateStats(List<LodTarget> snapshot) {
        long now = System.currentTimeMillis();
        if (now - statsTime < STATS_INTERVAL_MS) return;
        long done = completed.get();
        if (statsTime != 0) rate = (done - statsCompleted) * 1000.0 / (now - statsTime);
        statsTime = now;
        statsCompleted = done;
        remaining.clear();
        for (LodTarget target : snapshot) {
            LongSet skip = abandoned.getOrDefault(target.level().dimension(), LongSet.of());
            int missing = 0;
            int radius = target.radius();
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dx = -radius; dx <= radius; dx++) {
                    int x = target.chunkX() + dx;
                    int z = target.chunkZ() + dz;
                    if (target.wants(x, z) && !skip.contains(ChunkPos.asLong(x, z))) missing++;
                }
            }
            remaining.put(target.player(), missing);
        }
    }

    private void dropIdleDimensions(List<LodTarget> snapshot) {
        dimensions.entrySet().removeIf(entry -> {
            for (LodTarget target : snapshot) {
                if (target.level().dimension() == entry.getKey()) return false;
            }
            if (entry.getValue().backlog() > 0) return false;
            entry.getValue().clear();
            return true;
        });
    }

    private static final class Cursor {
        final ResourceKey<Level> level;
        final int x;
        final int z;
        final int radius;
        final long created = System.currentTimeMillis();
        int ring = 1;

        Cursor(ResourceKey<Level> level, int x, int z, int radius) {
            this.level = level;
            this.x = x;
            this.z = z;
            this.radius = radius;
        }
    }
}
