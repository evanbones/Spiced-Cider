package com.evandev.spicedcider.util;

import com.mojang.logging.LogUtils;
import cpw.mods.modlauncher.serviceapi.ILaunchPluginService;
import net.neoforged.fml.loading.FMLPaths;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.spongepowered.asm.service.IClassBytecodeProvider;
import org.spongepowered.asm.service.IMixinService;
import org.spongepowered.asm.service.MixinService;
import org.spongepowered.asm.transformers.MixinClassReader;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

public class MixinClassNodeWarmup implements IClassBytecodeProvider {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final char BLOCKED_MARK = '!';
    private static final int WINDOW = 256;
    private static final int MAX_WORKERS = 40;
    private static final long WORKER_TIMEOUT_MS = 120_000L;
    private static final long IN_FLIGHT_WAIT_MS = 20L;
    private static final long BLOCKED_NANOS = 150_000_000L;
    private static volatile MixinClassNodeWarmup installed;

    private record Key(String name, int flags) {
    }

    private static class Worker {
        volatile Key current;
        volatile long started;
        volatile boolean abandoned;
    }

    private final IMixinService service;
    private final Field providerField;
    private final IClassBytecodeProvider delegate;
    private final ILaunchPluginService.ITransformerLoader loader;
    private final Path file;
    private final String stored;
    private final List<Key> order = new ArrayList<>();
    private final Map<Key, Integer> indices = new HashMap<>();
    private final Set<Key> blocked = ConcurrentHashMap.newKeySet();
    private final Map<Key, CompletableFuture<ClassNode>> pending = new ConcurrentHashMap<>();
    private final Set<Key> requested = new LinkedHashSet<>();
    private final List<Worker> workers = new CopyOnWriteArrayList<>();
    private final AtomicInteger next = new AtomicInteger();
    private final AtomicInteger hits = new AtomicInteger();
    private final AtomicInteger calls = new AtomicInteger();
    private final Object gate = new Object();
    private final ClassLoader context = Thread.currentThread().getContextClassLoader();
    private int consumed;
    private volatile boolean active = true;

    private MixinClassNodeWarmup(IMixinService service, Field providerField, IClassBytecodeProvider delegate,
                                 ILaunchPluginService.ITransformerLoader loader, Path file) {
        this.service = service;
        this.providerField = providerField;
        this.delegate = delegate;
        this.loader = loader;
        this.file = file;
        this.stored = read(file);
        for (String line : stored.split("\n")) {
            boolean mark = !line.isEmpty() && line.charAt(0) == BLOCKED_MARK;
            int space = line.indexOf(' ');
            if (space <= 0) continue;
            try {
                Key key = new Key(line.substring(space + 1), Integer.parseInt(line.substring(mark ? 1 : 0, space)));
                if (indices.putIfAbsent(key, order.size()) != null) continue;
                order.add(key);
                if (mark) blocked.add(key);
            } catch (NumberFormatException ignored) {
            }
        }
    }

    public static synchronized void install() {
        if (installed != null || !Boolean.parseBoolean(System.getProperty("spicedcider.mixinWarmup", "true"))) return;
        try {
            IMixinService service = MixinService.getService();
            Field providerField = field(service.getClass(), "bytecodeProvider");
            if (!(providerField.get(service) instanceof IClassBytecodeProvider delegate)) return;
            Field loaderField = field(delegate.getClass(), "transformerLoader");
            if (!(loaderField.get(delegate) instanceof ILaunchPluginService.ITransformerLoader loader)) return;
            Path file = FMLPaths.GAMEDIR.get().resolve(".cache").resolve("spicedcider").resolve("mixin-class-nodes.txt");
            MixinClassNodeWarmup warmup = new MixinClassNodeWarmup(service, providerField, delegate, loader, file);
            loadHelperClasses();
            providerField.set(service, warmup);
            installed = warmup;
            warmup.start();
        } catch (Throwable ignored) {
        }
    }

    private static void loadHelperClasses() {
        Set.of(new Key("", 0)).contains(new Key("", 0));
        new Worker();
    }

    public static synchronized void finish() {
        MixinClassNodeWarmup warmup = installed;
        if (warmup == null || !warmup.active) return;
        warmup.stop();
    }

    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try {
                Field field = c.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static String read(Path file) {
        try {
            return Files.isRegularFile(file) ? Files.readString(file, StandardCharsets.UTF_8) : "";
        } catch (IOException e) {
            return "";
        }
    }

    private void start() {
        if (order.isEmpty()) return;
        int threads = Math.max(1, Math.min(8, Runtime.getRuntime().availableProcessors() - 2));
        for (int i = 0; i < threads; i++) spawn();
    }

    private void spawn() {
        if (workers.size() >= MAX_WORKERS) return;
        Worker worker = new Worker();
        workers.add(worker);
        Thread thread = new Thread(() -> work(worker), "Cider Core mixin warm-up " + workers.size());
        thread.setDaemon(true);
        thread.setContextClassLoader(context);
        thread.start();
    }

    private void work(Worker self) {
        long deadline = System.currentTimeMillis() + WORKER_TIMEOUT_MS;
        while (active && !self.abandoned) {
            int index = next.getAndIncrement();
            if (index >= order.size()) return;
            Key key = order.get(index);
            if (blocked.contains(key)) continue;
            CompletableFuture<ClassNode> future = new CompletableFuture<>();
            synchronized (gate) {
                while (active && index > consumed + WINDOW) {
                    long remaining = deadline - System.currentTimeMillis();
                    if (remaining <= 0) return;
                    try {
                        gate.wait(remaining);
                    } catch (InterruptedException e) {
                        return;
                    }
                }
                if (!active) return;
                if (requested.contains(key)) continue;
                pending.put(key, future);
            }
            long started = System.nanoTime();
            self.started = started;
            self.current = key;
            ClassNode node = null;
            try {
                byte[] bytes = loader.buildTransformedClassNodeFor(key.name);
                if (bytes != null && bytes.length > 0) {
                    node = new ClassNode();
                    new MixinClassReader(bytes, key.name).accept(node, key.flags);
                }
            } catch (Throwable ignored) {
                node = null;
            }
            self.current = null;
            if (System.nanoTime() - started > BLOCKED_NANOS) blocked.add(key);
            future.complete(node);
            if (!active) pending.clear();
            else if ((index & 255) == 0) prune(index - 8 * WINDOW);
        }
    }

    private void prune(int below) {
        if (below <= 0) return;
        pending.keySet().removeIf(key -> {
            Integer index = indices.get(key);
            return index != null && index < below;
        });
    }

    private void replaceStuckWorkers() {
        long now = System.nanoTime();
        for (Worker worker : workers) {
            Key key = worker.current;
            if (worker.abandoned || key == null || now - worker.started < BLOCKED_NANOS) continue;
            synchronized (gate) {
                if (worker.abandoned) continue;
                worker.abandoned = true;
                blocked.add(key);
                spawn();
            }
        }
    }

    private void stop() {
        active = false;
        synchronized (gate) {
            gate.notifyAll();
        }
        try {
            if (providerField.get(service) == this) providerField.set(service, delegate);
        } catch (Throwable ignored) {
        }
        pending.clear();
        StringBuilder out = new StringBuilder();
        int seen;
        synchronized (gate) {
            seen = requested.size();
            for (Key key : requested) {
                if (blocked.contains(key)) out.append(BLOCKED_MARK);
                out.append(key.flags).append(' ').append(key.name).append('\n');
            }
        }
        LOGGER.debug("Mixin class warm-up served {} of {} class nodes with {} workers, {} marked as blocking", hits.get(), seen, workers.size(), blocked.size());
        String text = out.toString();
        if (text.equals(stored)) return;
        try {
            Files.createDirectories(file.getParent());
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temp, text, StandardCharsets.UTF_8);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ignored) {
        }
    }

    @Override
    public ClassNode getClassNode(String name) throws ClassNotFoundException, IOException {
        return delegate.getClassNode(name);
    }

    @Override
    public ClassNode getClassNode(String name, boolean runTransformers) throws ClassNotFoundException, IOException {
        return delegate.getClassNode(name, runTransformers);
    }

    @Override
    public ClassNode getClassNode(String name, boolean runTransformers, int readerFlags) throws ClassNotFoundException, IOException {
        if (!active || !runTransformers) return delegate.getClassNode(name, runTransformers, readerFlags);
        ClassNode node = warmed(new Key(name.replace('/', '.'), readerFlags));
        if (node == null) return delegate.getClassNode(name, runTransformers, readerFlags);
        hits.incrementAndGet();
        return node;
    }

    private ClassNode warmed(Key key) {
        if ((calls.incrementAndGet() & 15) == 0) replaceStuckWorkers();
        CompletableFuture<ClassNode> future;
        synchronized (gate) {
            if (requested.add(key) && indices.containsKey(key)) {
                consumed++;
                gate.notifyAll();
            }
            future = pending.remove(key);
        }
        if (future == null) return null;
        try {
            return future.get(IN_FLIGHT_WAIT_MS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } catch (ExecutionException | TimeoutException e) {
            return null;
        }
    }
}
