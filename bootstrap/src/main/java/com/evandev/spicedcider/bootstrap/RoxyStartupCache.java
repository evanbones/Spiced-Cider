package com.evandev.spicedcider.bootstrap;

import cpw.mods.jarhandling.JarContents;
import cpw.mods.jarhandling.SecureJar;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.moddiscovery.readers.JarModsDotTomlModFileReader;
import net.neoforged.neoforgespi.locating.IDependencyLocator;
import net.neoforged.neoforgespi.locating.IDiscoveryPipeline;
import net.neoforged.neoforgespi.locating.IModFile;
import net.neoforged.neoforgespi.locating.IModFileReader;
import net.neoforged.neoforgespi.locating.ModFileDiscoveryAttributes;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;

final class RoxyStartupCache {
    static final String READER = "net.rasanovum.roxy.loader.RoxyFabricModReader";
    static final String LOCATOR = "net.rasanovum.roxy.loader.RoxyDependencyLocator";
    private static final Logger LOGGER = LogManager.getLogger("Cider Core");
    private static final Path TEMP = Path.of(System.getProperty("java.io.tmpdir", "")).toAbsolutePath();
    private static final String INDEX = "index.txt";
    private static final String VERSION = "2";

    static IModFile read(IModFileReader roxy, JarContents jar, ModFileDiscoveryAttributes attributes) {
        Path original = jar.getPrimaryPath();
        if (original == null || !Files.isRegularFile(original) || !isVoxy(jar)) return roxy.read(jar, attributes);
        Path directory = directory("voxy", List.of(original), roxy);
        if (directory == null) return roxy.read(jar, attributes);
        Path cached = directory.resolve("roxy-patched-voxy-cached.jar");
        if (Files.isRegularFile(cached)) return JarModsDotTomlModFileReader.createModFile(JarContents.of(cached), attributes);
        IModFile patched = roxy.read(jar, attributes);
        if (patched == null) return null;
        store(directory, () -> copy(patched.getFilePath(), cached));
        return Files.isRegularFile(cached) ? JarModsDotTomlModFileReader.createModFile(JarContents.of(cached), attributes) : patched;
    }

    static void scanMods(IDependencyLocator roxy, List<IModFile> loadedMods, IDiscoveryPipeline pipeline) {
        List<Path> paths = loadedMods.stream().map(IModFile::getFilePath).toList();
        Path directory = directory("libraries", paths, roxy);
        if (directory == null) {
            roxy.scanMods(loadedMods, pipeline);
            RoxyCommandStubs.add(roxy, loadedMods, pipeline);
            return;
        }
        List<IModFile> cached = load(directory);
        if (cached != null) {
            cached.forEach(pipeline::addModFile);
            return;
        }
        List<IModFile> added = new ArrayList<>();
        boolean[] complete = {true};
        IDiscoveryPipeline recording = recording(pipeline, added, complete);
        roxy.scanMods(loadedMods, recording);
        List<IModFile> present = new ArrayList<>(loadedMods);
        present.addAll(added);
        RoxyCommandStubs.add(roxy, present, recording);
        if (complete[0] && !added.isEmpty()) store(directory, () -> save(directory, added));
    }

    private static IDiscoveryPipeline recording(IDiscoveryPipeline pipeline, List<IModFile> added, boolean[] complete) {
        return (IDiscoveryPipeline) Proxy.newProxyInstance(IDiscoveryPipeline.class.getClassLoader(), new Class<?>[]{IDiscoveryPipeline.class}, (proxy, method, arguments) -> {
            if (method.getDeclaringClass() != Object.class) {
                if (method.getName().equals("addModFile")) added.add((IModFile) arguments[0]);
                else complete[0] = false;
            }
            try {
                return method.invoke(pipeline, arguments);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        });
    }

    private static List<IModFile> load(Path directory) {
        try {
            Path index = directory.resolve(INDEX);
            if (!Files.isRegularFile(index)) return null;
            List<IModFile> files = new ArrayList<>();
            for (String line : Files.readAllLines(index, StandardCharsets.UTF_8)) {
                int space = line.indexOf(' ');
                Path jar = directory.resolve(line.substring(space + 1));
                if (!Files.isRegularFile(jar)) return null;
                files.add(IModFile.create(SecureJar.from(JarContents.of(jar)), JarModsDotTomlModFileReader::manifestParser,
                        IModFile.Type.valueOf(line.substring(0, space)), ModFileDiscoveryAttributes.DEFAULT));
            }
            return files;
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not read Roxy's cached libraries", e);
            return null;
        }
    }

    private static void save(Path directory, List<IModFile> added) throws IOException {
        StringBuilder index = new StringBuilder();
        for (IModFile file : added) {
            Path source = file.getFilePath();
            String name = source.getFileName().toString().replaceAll("\\d{6,}-?", "");
            copy(source, directory.resolve(name));
            index.append(file.getType().name()).append(' ').append(name).append('\n');
        }
        Path partial = directory.resolve(INDEX + ".partial");
        Files.writeString(partial, index, StandardCharsets.UTF_8);
        Files.move(partial, directory.resolve(INDEX), StandardCopyOption.REPLACE_EXISTING);
    }

    private static void copy(Path source, Path target) throws IOException {
        Path partial = target.resolveSibling(target.getFileName() + ".partial");
        Files.copy(source, partial, StandardCopyOption.REPLACE_EXISTING);
        Files.move(partial, target, StandardCopyOption.REPLACE_EXISTING);
    }

    private static void store(Path directory, Writer writer) {
        try {
            Path parent = directory.getParent();
            if (Files.isDirectory(parent)) {
                try (Stream<Path> stale = Files.walk(parent)) {
                    stale.sorted(Comparator.reverseOrder()).filter(path -> !path.equals(parent)).forEach(path -> path.toFile().delete());
                }
            }
            Files.createDirectories(directory);
            writer.write();
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not cache Roxy's startup work", e);
        }
    }

    private static boolean isVoxy(JarContents jar) {
        return jar.findFile("client.voxy.mixins.json").isPresent()
                && jar.findFile("fabric.mod.json").isPresent()
                && jar.findFile("META-INF/neoforge.mods.toml").isEmpty();
    }

    private static Path directory(String kind, List<Path> inputs, Object roxy) {
        try {
            Path game = FMLPaths.GAMEDIR.get();
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(describe(Path.of(roxy.getClass().getProtectionDomain().getCodeSource().getLocation().toURI())));
            digest.update((VERSION + System.getProperty("os.name") + System.getProperty("os.arch") + System.getProperty("java.version")).getBytes(StandardCharsets.UTF_8));
            Path options = FMLPaths.CONFIGDIR.get().resolve("roxy-compat.json");
            if (Files.isRegularFile(options)) digest.update(Files.readAllBytes(options));
            for (Path input : inputs) digest.update(describe(input));
            return game.resolve(".cache").resolve("spicedcider").resolve("roxy").resolve(kind).resolve(HexFormat.of().formatHex(digest.digest(), 0, 12));
        } catch (Exception e) {
            LOGGER.debug("Roxy's startup work can't be cached", e);
            return null;
        }
    }

    private static byte[] describe(Path path) throws IOException {
        String text;
        if (path == null) text = "-";
        else if (path.getFileSystem() != FileSystems.getDefault()) text = "nested|" + path;
        else {
            BasicFileAttributes file = Files.readAttributes(path, BasicFileAttributes.class);
            text = path.toAbsolutePath().startsWith(TEMP)
                    ? path.getFileName().toString().replaceAll("\\d{6,}", "#")
                    : path + "|" + file.size() + "|" + file.lastModifiedTime().toMillis();
        }
        return (text + "\n").getBytes(StandardCharsets.UTF_8);
    }

    private interface Writer {
        void write() throws IOException;
    }
}
